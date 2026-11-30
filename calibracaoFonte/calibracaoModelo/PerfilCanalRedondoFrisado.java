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
public class PerfilCanalRedondoFrisado extends Perfil{
    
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
     *a mesa do cilindro, ou seja se ela ocorrer fora do canal. 
     */
    
    private CanalRedondo canal;
    private double xVar, yVar, luz, raioLuz, xCentroM, xC, yC, yF;
    private double [] x0y0;
    
    /** Creates a new instance of PerfilCanalRedondoFrisado */
    public PerfilCanalRedondoFrisado() {
        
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
        
            PerfilCanalRedondo.cortaFrisando();                    
           
                return xVar;
    }
    
    public double yIntercessao(){        
        
            PerfilCanalRedondo.cortaFrisando();           
                       
                return yVar;
    }
    
    public double [] pontos(){
        
        x0y0 = new double[30];
        
        x0y0[0] = xIntercessao();
        x0y0[1] = luz / 2;        
        x0y0[2] = canal.xFimCanal();
        x0y0[3] = luz / 2;
        x0y0[4] = canal.pontos()[2];
        x0y0[5] = canal.pontos()[3] + luz / 2;
        x0y0[6] = canal.pontos()[0];
        x0y0[7] = canal.pontos()[1] + luz / 2;
        x0y0[8] = canal.xInicioCanal();
        x0y0[9] = x0y0[3];
        x0y0[10] = -x0y0[0]; 
        x0y0[11] = x0y0[1]; 
        x0y0[12] = -xIntercessao();
        x0y0[13] = -luz / 2;        
        x0y0[14] = -canal.xFimCanal();
        x0y0[15] = -luz / 2;
        x0y0[16] = -canal.pontos()[2];
        x0y0[17] = -(canal.pontos()[3]  + luz / 2);
        x0y0[18] = -canal.pontos()[0];
        x0y0[19] = -(canal.pontos()[1]  + luz / 2);
        x0y0[20] = -canal.xInicioCanal();
        x0y0[21] = -x0y0[3];
        x0y0[22] = x0y0[0]; 
        x0y0[23] = -x0y0[1]; 
        
        return x0y0;
    }
    
    
    public double valorDeYPos(double x){
        
        if ( x > pontos()[0] && x <= xInicio )
            return Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return pontos()[1];
        else if ( x > pontos()[4] && x <= pontos()[2] && canal.getraioSaida() == 0)
            
            return Math.min((pontos()[3] + ( pontos()[5] - pontos()[3] ) / ( pontos()[4] - pontos()[2] ) * ( x - pontos()[2] )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        else if ( x > pontos()[4] && x <= pontos()[2] && canal.getraioSaida() != 0)
            
            return Math.min( yC + Math.sqrt(canal.getraioSaida()*canal.getraioSaida() - ( x - xC)*(x - xC)),
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )
            
            return Math.min( luz / 2 - canal.distMesaCentro() + ( Math.sqrt ( Math.pow (canal.raioFundo , 2) - x*x )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        
        else if ( x > pontos()[8] && x <= pontos()[6] && canal.getraioSaida() == 0 )
            
            return Math.min((pontos()[9] + ( pontos()[7] - pontos()[9] ) / ( pontos()[6] - pontos()[8] ) * ( x - pontos()[8] )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) ));
        
        else if ( x > pontos()[8] && x <= pontos()[6] && canal.getraioSaida() != 0 )
            
            return Math.min(luz / 2 + yC + Math.sqrt(canal.getraioSaida()*canal.getraioSaida() - ( x + xC)*(x + xC)),
                    Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) ));
                
        else if ( x > pontos()[10] && x<= pontos()[8] )
            return pontos()[11];        
      
        else 
            return Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
    public double valorDeYNeg(double x){
        
       if ( x > pontos()[0] && x <= xInicio )
            return -Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return -pontos()[1];
        else if ( x > pontos()[4] && x <= pontos()[2] && canal.getraioSaida() == 0)
            
            return -Math.min((pontos()[3] + ( pontos()[5] - pontos()[3] ) / ( pontos()[4] - pontos()[2] ) * ( x - pontos()[2] )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        else if ( x > pontos()[4] && x <= pontos()[2] && canal.getraioSaida() != 0)
            
            return -Math.min(luz / 2 + yC + Math.sqrt(canal.getraioSaida()*canal.getraioSaida() - ( x - xC)*(x - xC)),
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )
            
            return -Math.min( luz / 2 - canal.distMesaCentro() + ( Math.sqrt ( Math.pow (canal.raioFundo , 2) - x*x )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) ));
        
        else if ( x > pontos()[8] && x <= pontos()[6] && canal.getraioSaida() == 0 )
            
            return -Math.min((pontos()[9] + ( pontos()[7] - pontos()[9] ) / ( pontos()[6] - pontos()[8] ) * ( x - pontos()[8] )) , 
                    Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) ));
        
        else if ( x > pontos()[8] && x <= pontos()[6] && canal.getraioSaida() != 0 )
            
            return -Math.min(luz / 2 + yC + Math.sqrt(canal.getraioSaida()*canal.getraioSaida() - ( x + xC)*(x + xC)),
                    Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) ));
                
        else if ( x > pontos()[10] && x<= pontos()[8] )
            return -pontos()[11];        
      
        else 
            return -Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
    public double valorDeR ( double teta ){
        
        if ( Math.tan(teta) > -pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[1] / pontos()[0]  ){
            
            double termox2 = 1;
            double termox = -2*xCentroM*Math.abs(Math.cos(teta));
            double termoIndependente = xCentroM*xCentroM - raioLuz*raioLuz;
            Equacao2Grau equacao = new Equacao2Grau( termox2 , termox , termoIndependente );
            return equacao.raizMaior();
        }
               
        
        else if ( ( Math.tan(teta) > pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[3] / pontos()[2] ) ||
               ( Math.tan(teta) > pontos()[9] / pontos()[8] && Math.tan(teta) < pontos()[11] / pontos()[10] ) ) 
            return luz / ( 2 * Math.abs( Math.sin ( teta ) ) );
                
        
        else if ( ( Math.tan(teta) > pontos()[3] / pontos()[2] && Math.tan(teta) < pontos()[5] / pontos()[4] )||
                ( Math.tan(teta) > pontos()[7] / pontos()[6] && Math.tan(teta) < pontos()[9] / pontos()[8] )) {
            
            double termox2 = 1;
            double termox = - ( 2*xC*Math.abs( Math.cos(teta) ) + 2*yC*Math.abs( Math.sin(teta) ) );            
            double termoIndependente = xC*xC + yC*yC - canal.getraioSaida()*canal.getraioSaida();
            Equacao2Grau equacao = new Equacao2Grau( termox2 , termox , termoIndependente );
            return equacao.raizMaior();
        }       
        
        else {
            double termox2 = 1;
            double termox = - ( 2*yF*Math.abs( Math.sin(teta) ) );            
            double termoIndependente = yF*yF - canal.raioFundo*canal.raioFundo;
            Equacao2Grau equacao = new Equacao2Grau( termox2 , termox , termoIndependente );
            return equacao.raizMaior();
        }     
            
            
    }
    
}
