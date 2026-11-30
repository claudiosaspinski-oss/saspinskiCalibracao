/*Copyright 2007 Jose C. Bandeira R. Cardoso

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/

package calibracaoModelo;

/**
 *
 * @author jcbrc
 */
public class PerfilCanalRedondoMagro extends Perfil{
    
    /*O modelo usa o método dos retângulos equivalentes. Para isso deve ser 
     *calculada a intercessão entre o perfil de entrada e o canal dos 
     *cilindros. Isso é feito na classe Entrada. Depois é calculada a largura do
     *perfil de saída na classe Passe.
     *Agora falta construir o perfil de saída do passe. Ele é a união do trecho
     *de material em contato com o canal, que segue portanto as equações deste,
     *e um raio que liga o ponto de "descolamento" com o canal com o ponto 
     *correspondente à largura máxima, situado entre os cilindros.
     *Como os canais são figuras geométricas formadas pela união
     *de segmentos de reta e arcos de círculo, é preciso considerar caso a 
     *caso as possibilidades de intercessão entre o perfil de entrada e a 
     *equação de cada trecho de canal para depois calcular o raio e assim
     *definir a equação do perfil de saída.
     *Nesse caso, analisa-se a possibilidade da intercessão entre o perfil e 
     *o raio principal do redondo.  
     */
    
    private CanalRedondo canal;
    private double xVar, yVar, luz, raioLuz, xCentroM, xC, yC, yF;
    private double [] x0y0;
    
    /** Creates a new instance of PerfilCanalRedondoMagro */
    public PerfilCanalRedondoMagro() {
        
        xVar = PerfilCanalRedondo.getXVar();
        yVar = PerfilCanalRedondo.getYVar();  
        luz = PerfilCanalRedondo.getLuz();
        raioLuz = PerfilCanalRedondo.getRaioLuz();
        xCentroM = PerfilCanalRedondo.getXCentroM();        
        canal = PerfilCanalRedondo.getCanalRedondo();
        yF = PerfilCanalRedondo.getYF(); 
        xC = PerfilCanalRedondo.getXC();
        yC = PerfilCanalRedondo.getYC();
    }
    
    public double xIntercessao(){        
        
            PerfilCanalRedondo.cortaNoRaio();                    
           
                //return xVar;
            return PerfilCanalRedondo.getXVar();
    }
    
    public double yIntercessao(){        
        
            PerfilCanalRedondo.cortaNoRaio();           
                       
                //return yVar;
            return PerfilCanalRedondo.getYVar();
    }
    
    public double [] pontos(){
        
        x0y0 = new double[30];
        
        x0y0[0] = xIntercessao();
        x0y0[1] = yIntercessao();       
        x0y0[2] = -x0y0[0];
        x0y0[3] = x0y0[1];  
        x0y0[4] = -xIntercessao();
        x0y0[5] = -yIntercessao();       
        x0y0[6] = x0y0[0];
        x0y0[7] = -x0y0[1];  
        
        return x0y0;
    }
    
    
    public double valorDeYPos(double x){      
        
        if ( x > pontos()[0] && x <= xInicio )
            return Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )                    
            return  luz / 2 + Math.sqrt ( Math.pow (canal.raioFundo,2) - x*x ); 
        
        else 
            return Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
    public double valorDeYNeg(double x){        
       
            if ( x > pontos()[0] && x <= xInicio )
            return -Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )                    
            return -( luz / 2 + Math.sqrt ( Math.pow (canal.raioFundo,2) - x*x )); 
        
        else 
            return -Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
               
    }
    
    public double valorDeR( double teta ){        
        
        if ( Math.tan(teta) > -pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[1] / pontos()[0] ){
            
            double termox2 = 1;
            double termox = -2*xCentroM*Math.abs( Math.cos(teta) );
            double termoIndependente = xCentroM*xCentroM - raioLuz*raioLuz;
            Equacao2Grau equacao = new Equacao2Grau( termox2 , termox , termoIndependente );
            return equacao.raizMaior();
        }
          
        
        else {
            double termox2 = 1;
            double termox = -2*yF*Math.abs( Math.sin(teta) );            
            double termoIndependente = yF*yF - canal.raioFundo*canal.raioFundo;            
            Equacao2Grau equacao = new Equacao2Grau( termox2 , termox , termoIndependente );
            return equacao.raizMaior();           
        }
    }   
    
}
