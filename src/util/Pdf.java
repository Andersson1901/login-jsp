// Autor: Rodriguez Alvarado Andersson Eduardo
package util;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.*;

// Genera un PDF A4 horizontal sin librerías. Cada entrada del mapa es una sección con su tabla (la primera fila es el
// encabezado), el mismo formato que recibe Excel. Usa Helvetica estándar; lo que no existe en WinAnsi sale como "?".
public final class Pdf {
    private static final int ANCHO=842, ALTO=595, MARGEN=36;
    private static final double FILA=14, TEXTO=8.5;
    private static final Charset WIN_ANSI=Charset.forName("windows-1252");
    // Anchos de Helvetica (milésimas de em) de los caracteres 32 a 126.
    private static final int[] ANCHOS={278,278,355,556,556,889,667,191,333,333,389,584,278,333,278,278,556,556,556,556,556,556,556,556,556,556,278,278,584,584,584,556,1015,667,667,722,722,667,611,778,722,278,500,667,556,833,722,778,667,778,722,667,611,722,667,944,667,667,611,278,278,278,469,556,333,556,556,500,556,556,278,556,556,222,222,500,222,833,556,556,556,556,333,500,278,556,500,722,500,500,500,334,260,334,584};
    private Pdf() { }

    // Las secciones con más de maximoFilas filas se cortan y se avisa cuántas hay en total.
    public static void escribir(OutputStream salida,String titulo,Map<String,List<Object[]>> secciones,int maximoFilas) throws IOException {
        Documento d=new Documento();
        d.texto(MARGEN,d.y-=16,true,16,titulo); d.y-=10;
        for(Map.Entry<String,List<Object[]>> seccion:secciones.entrySet()) {
            if(d.y<MARGEN+FILA*4) d.nueva();
            d.y-=8; d.texto(MARGEN,d.y-=12,true,11,seccion.getKey()); d.y-=6;
            d.tabla(seccion.getValue(),maximoFilas);
        }
        d.escribir(salida);
    }

    private static String limpio(String texto) { return texto.replaceAll("\\p{Cntrl}"," "); }
    private static String valor(Object dato) {
        if(dato==null) return "";
        if(dato instanceof BigDecimal) return String.format(Locale.ROOT,"%,.2f",((BigDecimal)dato).setScale(2,RoundingMode.HALF_UP));
        return limpio(dato.toString());
    }
    private static double ancho(String texto) {
        double suma=0;
        for(char c:texto.toCharArray()) suma+=anchoDe(c);
        return suma*TEXTO/1000;
    }
    private static int anchoDe(char c) {
        if(c>=32 && c<=126) return ANCHOS[c-32];
        if(c=='…' || c=='—') return 1000;
        if(c=='°') return 400;
        if(c=='¿') return 611;
        if(c=='¡') return 333;
        String base=Normalizer.normalize(String.valueOf(c),Normalizer.Form.NFD);
        char b=base.charAt(0);
        return b>=32 && b<=126 ? ANCHOS[b-32] : 556;
    }
    private static String recortar(String texto,double maximo) {
        if(ancho(texto)<=maximo) return texto;
        String corto=texto;
        while(corto.length()>1 && ancho(corto+"…")>maximo) corto=corto.substring(0,corto.length()-1);
        return corto+"…";
    }
    private static String n(double numero) { return String.format(Locale.ROOT,"%.2f",numero); }
    // Cadena de texto PDF en WinAnsi: ASCII con escapes, para que el contenido siga siendo texto simple.
    private static String cadena(String texto) {
        StringBuilder s=new StringBuilder("(");
        for(byte b:texto.getBytes(WIN_ANSI)) {
            int c=b&0xFF;
            if(c=='\\' || c=='(' || c==')') s.append('\\').append((char)c);
            else if(c<32 || c>126) s.append(String.format("\\%03o",c));
            else s.append((char)c);
        }
        return s.append(')').toString();
    }

    private static final class Documento {
        final List<StringBuilder> paginas=new ArrayList<>();
        StringBuilder actual;
        double y;
        Documento() { nueva(); }
        void nueva() { actual=new StringBuilder(); paginas.add(actual); y=ALTO-MARGEN; }
        void texto(double x,double base,boolean negrita,double tamano,String texto) {
            actual.append("BT /F").append(negrita?2:1).append(' ').append(n(tamano)).append(" Tf ").append(n(x)).append(' ').append(n(base)).append(" Td ").append(cadena(texto)).append(" Tj ET\n");
        }
        void tabla(List<Object[]> filas,int maximo) {
            if(filas.isEmpty()) return;
            int mostradas=Math.min(filas.size()-1,maximo), columnas=filas.stream().mapToInt(f -> f.length).max().orElse(1);
            double[] w=new double[columnas]; double suma=0;
            for(int c=0;c<columnas;c++) {
                for(int f=0;f<=mostradas;f++) if(c<filas.get(f).length) w[c]=Math.max(w[c],ancho(valor(filas.get(f)[c]))*(f==0?1.1:1)+10);
                suma+=w[c];
            }
            double disponible=ANCHO-2*MARGEN;
            if(suma>disponible) for(int c=0;c<columnas;c++) w[c]*=disponible/suma;
            encabezado(filas.get(0),w);
            for(int f=1;f<=mostradas;f++) {
                if(y<MARGEN+FILA*2) { nueva(); encabezado(filas.get(0),w); }
                fila(filas.get(f),w,false);
            }
            if(filas.size()==1) texto(MARGEN,y-=FILA,false,TEXTO,"Sin datos en este rango.");
            if(filas.size()-1>mostradas) texto(MARGEN,y-=FILA,false,TEXTO,"Se muestran las primeras "+mostradas+" de "+(filas.size()-1)+" filas; el Excel trae el detalle completo.");
        }
        void encabezado(Object[] fila,double[] w) {
            double ancho=0; for(double c:w) ancho+=c;
            actual.append("0.90 g ").append(n(MARGEN)).append(' ').append(n(y-FILA)).append(' ').append(n(ancho)).append(' ').append(n(FILA)).append(" re f 0 g\n");
            fila(fila,w,true);
        }
        void fila(Object[] fila,double[] w,boolean negrita) {
            y-=FILA; double x=MARGEN, total=0;
            for(int c=0;c<w.length;c++) {
                total+=w[c];
                if(c>=fila.length || fila[c]==null) { x+=w[c]; continue; }
                String t=recortar(valor(fila[c]),w[c]-8);
                // Los números van a la derecha para que se lean en columna.
                double desplazamiento=fila[c] instanceof Number ? w[c]-4-ancho(t)*(negrita?1.1:1) : 4;
                texto(x+desplazamiento,y+4,negrita,TEXTO,t);
                x+=w[c];
            }
            actual.append("0.80 G 0.4 w ").append(n(MARGEN)).append(' ').append(n(y)).append(" m ").append(n(MARGEN+total)).append(' ').append(n(y)).append(" l S 0 G\n");
        }
        void escribir(OutputStream salida) throws IOException {
            int total=paginas.size();
            for(int i=0;i<total;i++) { StringBuilder p=paginas.get(i); y=0; actual=p; texto(ANCHO-MARGEN-ancho("Página "+(i+1)+" de "+total),MARGEN/2.0,false,TEXTO,"Página "+(i+1)+" de "+total); }
            ByteArrayOutputStream out=new ByteArrayOutputStream(); List<Integer> posiciones=new ArrayList<>();
            out.write("%PDF-1.4\n".getBytes(WIN_ANSI));
            StringBuilder hijos=new StringBuilder();
            for(int i=0;i<total;i++) hijos.append(5+2*i).append(" 0 R ");
            objeto(out,posiciones,"<< /Type /Catalog /Pages 2 0 R >>");
            objeto(out,posiciones,"<< /Type /Pages /Kids ["+hijos+"] /Count "+total+" >>");
            objeto(out,posiciones,"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
            objeto(out,posiciones,"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
            for(int i=0;i<total;i++) {
                String contenido=paginas.get(i).toString();
                objeto(out,posiciones,"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 "+ANCHO+" "+ALTO+"] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents "+(6+2*i)+" 0 R >>");
                objeto(out,posiciones,"<< /Length "+contenido.length()+" >>\nstream\n"+contenido+"endstream");
            }
            int xref=out.size();
            StringBuilder tabla=new StringBuilder("xref\n0 "+(posiciones.size()+1)+"\n0000000000 65535 f \n");
            for(int p:posiciones) tabla.append(String.format("%010d 00000 n \n",p));
            tabla.append("trailer\n<< /Size "+(posiciones.size()+1)+" /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n");
            out.write(tabla.toString().getBytes(WIN_ANSI));
            out.writeTo(salida);
        }
        private static void objeto(ByteArrayOutputStream out,List<Integer> posiciones,String cuerpo) throws IOException {
            posiciones.add(out.size());
            out.write(((posiciones.size())+" 0 obj\n"+cuerpo+"\nendobj\n").getBytes(WIN_ANSI));
        }
    }
}
