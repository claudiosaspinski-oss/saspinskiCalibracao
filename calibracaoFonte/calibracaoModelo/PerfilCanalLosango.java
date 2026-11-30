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

public class PerfilCanalLosango extends Perfil{
    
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
     *Nesse caso, verifica-se onde a intercessão ocorreu, e aciona-se a classe
     *que lida com o trecho respectivo (raio do fundo, trecho reto inclinado, 
     *ou mesa do cilindro).    . 
     */
    
    private static double xVar, yVar, luz, raioLuz, xCentroM, xC, yC, yF;
    private double largura, x0, y0, x1, y1;    
    private Intercessao intercessao;    
    private PerfilCanalLosangoFrisado frisado;
    private PerfilCanalLosangoCheio cheio;    
    private PerfilCanalLosangoChupado chupado;
    private static CanalQuadrado canal;
    
    /** Creates a new instance of PerfilCanalLosango */
    public PerfilCanalLosango( CanalQuadrado c , double larg , double luz$ , double raio ) {
        
        canal = c;
        largura = larg;
        luz = luz$;
        raioLuz = raio;
        tipo = RESULTANTE;  
        xCentroM = largura / 2 - raioLuz;
        xInicio = largura / 2;
        yInicio = 0;  
        yF = canal.profundidade - canal.raioFundo + luz / 2;
        
        x0y0 = new double [24];
        
        cortaFrisando(); //calcula a abcissa da intercessão com a mesa do cilindro     
        if ( xVar < canal.xFimCanal())
            cortaNaParede(); //calcula a abcissa e ordenada da intercessão com a parte
        //reta do canal se este não frisar
        if ( xVar < canal.pontos()[2])
            cortaNoRaio(); //calcula a abcissa e ordenada da intercessão com o raio 
        // de fundo do canal se a intercessão for no raio. 
        
        frisado = new PerfilCanalLosangoFrisado(); 
        cheio = new PerfilCanalLosangoCheio();        
        chupado = new PerfilCanalLosangoChupado();
    }
    
    public double valorDeYPos(double x){
    // para cada tipo de intercessão, remete o cálculo de y = f(x) para a 
    // classe interna correspondente. Parte superior do perfil        
        if ( xVar > canal.xFimCanal())
            return frisado.valorDeYPos(x);  
        else if ( xVar > canal.pontos()[2])
            return cheio.valorDeYPos(x);       
        else 
            return chupado.valorDeYPos(x);   
    }
    
    
    public double valorDeYNeg(double x){
    // para cada tipo de intercessão, remete o cálculo de y = f(x) para a 
    // classe interna correspondente. Parte inferior do perfil           
        if ( xVar > canal.xFimCanal())
            return frisado.valorDeYNeg(x);  
        else if ( xVar > canal.pontos()[2])
            return cheio.valorDeYNeg(x);       
        else 
            return chupado.valorDeYNeg(x); 
      
    }
    
    public double valorDeR(double teta){
    // para cada tipo de intercessão, remete o cálculo de y = f(x) para a 
    // classe interna correspondente. Parte inferior do perfil           
        if ( xVar > canal.xFimCanal())
            return frisado.valorDeR(teta);  
        else if ( xVar > canal.pontos()[2])
            return cheio.valorDeR(teta);       
        else 
            return chupado.valorDeR(teta); 
      
    }
    
    public void cortaFrisando(){
    // calcula a intercessão do material com a mesa do cilindro como se fosse
    // uma mesa lisa, ou seja como se não existisse canal.    
        x0 = 0;
        x1 = 1;
        y0 = luz / 2;
        y1 = y0;
            
        intercessao = new Intercessao ( x0 ,y0 ,x1 ,y1 ,xCentroM ,0 ,raioLuz );
     // se houver intercessão retorna os valores de x e y.    
        if ( intercessao.getXMaior() != 9999 ){
            xVar = intercessao.getXMaior();
            yVar = canal.valorDeY(xVar) + luz / 2;
        }
        
        else{// caso contrário o raio é muito pequeno, portanto força-o a um
            // tamanho razoável, no caso igual a altura do canal.
            raioLuz = 2 * canal.profundidade + luz;
            xCentroM = largura / 2 - raioLuz;
            intercessao = new Intercessao ( x0 ,y0 ,x1 ,y1 ,xCentroM ,0 ,raioLuz );
            xVar = intercessao.getXMaior();
            yVar = canal.valorDeY(xVar) + luz / 2;
        }
            
    }
    
    public void cortaNaParede(){
    // calcula a intercessão do material com parte reta do canal losângo. Esse método só é chamado se
    // o material não frisar, ou seja a intercessão é dentro do canal.      
        x0 = canal.pontos()[2];
        y0 = canal.pontos()[3] + luz / 2;
        x1 = canal.xFimCanal();
        y1 = canal.yFimCanal() + luz / 2; 
        
        intercessao = new Intercessao ( x0, y0, x1, y1, xCentroM, 0, raioLuz );
        
        if ( intercessao.getXMaior() != 9999 ){
     // se houver intercessão retorna os valores de x e y.        
            xVar = intercessao.getXMaior();
            yVar = canal.valorDeY(xVar) + luz / 2;
        }
        
        else{// caso contrário talvez a intercessão seja no raio. Retorna então um valor de 
            // abcissa da intercessão como estando no início do raio de fundo para forçar
            // o teste do método cortaNoRaio().
            
            xVar = canal.pontos()[2] - 0.001;
            }    
        
    }
    
    public void cortaNoRaio(){
    // calcula a intercessão do material com o raio de fundo do canal losângo. Esse método só é chamado se
    // o material não frisar e nem tocar na parte reta do canal.  
        intercessao = new Intercessao ( xCentroM, 0, 0, luz / 2 + canal.profundidade - canal.raioFundo, raioLuz, canal.raioFundo );
        if (intercessao.getXMaior() != 9999 && (( intercessao.getXMaior() < xVar && intercessao.getXMaior() >= 0 ) ||
                 ( intercessao.getXMenor() < xVar && intercessao.getXMenor() >= 0 )) && intercessao.getYMaior() >= yVar){      
    // se houver intercessão e essa for na parte do raio entre o topo do canal e a tangente com a parte reta 
    //retorna os valores de x e y.          
            xVar = intercessao.getXMenor();
            yVar = canal.valorDeY(xVar) + luz / 2;
        }
        else{// caso contrário o raio é muito pequeno, portanto força-o a um valor alto, se aproximando a uma parede vertical
            raioLuz = 10000;
            xCentroM = largura / 2 - raioLuz;
            intercessao = new Intercessao ( xCentroM, 0, 0, luz / 2 + canal.profundidade - canal.raioFundo, raioLuz, canal.raioFundo );
            
            xVar = intercessao.getXMenor();
            yVar = canal.valorDeY(xVar) + luz / 2;
        }
    }
    
    /*private class PerfilCanalLosangoFrisado  {
    // Essa classe calcula os valores de y = f(x) do perfil em cada trecho de
    // curva ou seja para cada tipo de equação. A classe só é chamada se o
    // canal estiver frisado.        
      
       
    public double [] pontos(){
    // pontos em que há mudança de tipo de linha, e consequentemente do tipo
    // de equação y = f(x) para o caso em que o canal frisa       
        
        x0y0[0] = xVar;
        x0y0[1] = yVar;        
        x0y0[2] = canal.xFimCanal();
        x0y0[3] = luz / 2;        
        x0y0[4] = canal.pontos()[2];
        x0y0[5] = canal.pontos()[3] + luz / 2;
        x0y0[6] = canal.pontos()[0];
        x0y0[7] = canal.pontos()[1] + luz / 2;
        x0y0[8] = -x0y0[2];
        x0y0[9] = x0y0[3];
        x0y0[10] = -x0y0[0];
        x0y0[11] = x0y0[1];
        x0y0[12] = -xVar;
        x0y0[13] = -yVar;        
        x0y0[14] = -canal.xFimCanal();
        x0y0[15] = -luz / 2;        
        x0y0[16] = -canal.pontos()[2];
        x0y0[17] = -(canal.pontos()[3] + luz / 2);
        x0y0[18] = -canal.pontos()[0];
        x0y0[19] = -(canal.pontos()[1] + luz / 2);
        x0y0[20] = x0y0[2];
        x0y0[21] = -x0y0[3];
        x0y0[22] = x0y0[0];
        x0y0[23] = -x0y0[1];
        
        return x0y0;
    }
    
    
    public double valorDeYPos(double x){
    // calcula o y para cada x em cada tipo de curva da parte superior, da direita para a esquerda quando o canal frisa.      
        if ( x > pontos()[0] && x <= xInicio )
            return Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );//na parte superior do raio do friso direito
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return pontos()[1];// no friso lado direito, contato com a mesa do cilindro superior
        
        else if ( x > pontos()[4] && x <= pontos()[2] )
        // acompanhando a parte reta do lado direito do canal superior    
            return ( pontos()[3] + ( pontos()[5] - pontos()[3] ) / ( pontos()[4] - pontos()[2] ) * ( x - pontos()[2] ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )
        // acompanhando o raio de fundo do canal superior     
            return   canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x );
        
        else if ( x > pontos()[8] && x <= pontos()[6] )        
        // acompanhando a parte reta do lado esquerdo do canal superior  
            return ( pontos()[9] + ( pontos()[7] - pontos()[9] ) / ( pontos()[6] - pontos()[8] ) * ( x - pontos()[8] ));
        
        else if ( x > pontos()[10] && x<= pontos()[8] )
            return pontos()[1];// no friso lado esquerdo, contato com a mesa do cilindro superior
        else 
            return Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );//na parte superior do raio do friso esquerdo
        
    }
    
    public double valorDeYNeg(double x){
    // calcula o y para cada x em cada tipo de curva da parte inferior, da direita para a esquerda quando o canal frisa.     
       if ( x > pontos()[0] && x <= xInicio )
            return -Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );//na parte inferior do raio do friso direito
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return -pontos()[1];// no friso lado direito, contato com a mesa do cilindro inferior
        
        else if ( x > pontos()[4] && x <= pontos()[2] )
        // acompanhando a parte reta do lado direito do canal superior    
            return -( pontos()[3] + ( pontos()[5] - pontos()[3] ) / ( pontos()[4] - pontos()[2] ) * ( x - pontos()[2] ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )
        // acompanhando o raio de fundo do canal inferior    
            return   -(canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x ));
        
        else if ( x > pontos()[8] && x <= pontos()[6] )        
       // acompanhando a parte reta do lado esquerdo do canal inferior 
            return -( pontos()[9] + ( pontos()[7] - pontos()[9] ) / ( pontos()[6] - pontos()[8] ) * ( x - pontos()[8] ));
        
        else if ( x > pontos()[10] && x<= pontos()[8] )
            return -pontos()[1];// no friso lado esquerdo, contato com a mesa do cilindro superior
       
        else 
            return -Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );//na parte superior do raio do friso esquerdo
        
    }
    
     public double valorDeR(double teta){
         
         if ( Math.tan(teta) > - pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[1] / pontos()[0] ){
            
            
            double termox2 = 1;
            double termox = - 2 * xCentroM * Math.abs(Math.cos(teta));
            double termoIndependente = xCentroM * xCentroM - raioLuz*raioLuz; 
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);
            return equacao.raizMaior();           
        }
                 
         else if (  Math.tan(teta) > pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[3] / pontos()[2] || 
                 Math.tan(teta) < -pontos()[1] / pontos()[0] && Math.tan(teta) > -pontos()[3] / pontos()[2] )
            return luz / ( 2 * Math.abs( Math.sin(teta) ));
                      
         
         else if (  Math.tan(teta) > pontos()[3] / pontos()[2] && Math.tan(teta) < pontos()[5] / pontos()[4] || 
                 Math.tan(teta) > pontos()[7] / pontos()[6] && Math.tan(teta) < pontos()[9] / pontos()[8] )
             return ( canal.alturaTeorica() + luz / 2 ) / 
                     ( Math.abs(Math.sin ( teta )) + ( Math.abs( Math.cos( teta ) * Math.tan( canal.anguloComHorizontal() ) ) ) );         
         
         
         else {                         
            
            double termox2 = 1;
            double termox = - 2*yF*Math.abs ( Math.sin(teta) );
            double termoIndependente = yF*yF - canal.raioFundo*canal.raioFundo; 
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);
            return equacao.raizMaior();  
         }
              
     }
        
    
}
    private class PerfilCanalLosangoCheio  {
           
            
    public double [] pontos(){
        
        
        x0y0[0] = xVar;
        x0y0[1] = yVar;       
        x0y0[2] = canal.pontos()[2];
        x0y0[3] = canal.pontos()[3] + luz / 2;  
        x0y0[4] = canal.pontos()[0];
        x0y0[5] = canal.pontos()[1] + luz / 2; 
        x0y0[6] = -x0y0[0];
        x0y0[7] = x0y0[1];
        x0y0[8] = -xVar;
        x0y0[9] = -yVar;       
        x0y0[10] = -canal.pontos()[2];
        x0y0[11] = -(canal.pontos()[3] + luz / 2);  
        x0y0[12] = -canal.pontos()[0];
        x0y0[13] = -(canal.pontos()[1] + luz / 2); 
        x0y0[14] = x0y0[0];
        x0y0[15] = -x0y0[1];
        
        return x0y0;
    }
    
    
    public double valorDeYPos(double x){
        
        if ( x > pontos()[0] && x <= xInicio )
            return Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return  pontos()[1] + ( pontos()[3] - pontos()[1] ) / ( pontos()[2] - pontos()[0] ) * ( x - pontos()[0] );
        
        else if ( x > pontos()[4] && x <= pontos()[2] )
            return  ( canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )            
            return ( pontos()[7] + ( pontos()[5] - pontos()[7] ) / ( pontos()[4] - pontos()[6] ) * ( x - pontos()[6] ));   
        
        else 
            return Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
    public double valorDeYNeg(double x){
        
        if ( x > pontos()[0] && x <= xInicio )
            return -Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return  -(pontos()[1] + ( pontos()[3] - pontos()[1] ) / ( pontos()[2] - pontos()[0] ) * ( x - pontos()[0] ));
        
        else if ( x > pontos()[4] && x <= pontos()[2] )
            return  - ( canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x ));
        
        else if ( x > pontos()[6] && x <= pontos()[4] )            
            return -( pontos()[7] + ( pontos()[5] - pontos()[7] ) / ( pontos()[4] - pontos()[6] ) * ( x - pontos()[6] ));       
        else 
            return -Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
     public double valorDeR(double teta){
         
         if ( Math.tan(teta) > - pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[1] / pontos()[0] ){            
            
            double termox2 = 1;
            double termox = - 2 * xCentroM * Math.abs(Math.cos(teta));
            double termoIndependente = xCentroM * xCentroM - raioLuz*raioLuz; 
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);           
            return equacao.raizMaior();           
        }
                                   
         else if (  Math.tan(teta) > pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[3] / pontos()[2] ||
                 Math.tan(teta) > pontos()[5] / pontos()[4] && Math.tan(teta) < pontos()[7] / pontos()[6]){              
             return  ( canal.alturaTeorica() + luz / 2 ) / 
                     ( Math.abs(Math.sin (teta)) + Math.abs( Math.cos(teta) ) * ( Math.tan( canal.anguloComHorizontal() ) ) ) ;
         }               
         
         else {                          
            
            double termox2 = 1;
            double termox = - 2*yF*Math.abs(Math.sin(teta));
            double termoIndependente = yF*yF - canal.raioFundo*canal.raioFundo;
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);
            
            return equacao.raizMaior();  
         }    
         
           
}
    }
    private class PerfilCanalLosangoChupado  {
       
    
    public double [] pontos(){
        
        
        x0y0[0] = xVar;
        x0y0[1] = yVar;      
        x0y0[2] = -x0y0[0];
        x0y0[3] = x0y0[1];
        x0y0[4] = -xVar;
        x0y0[5] = -yVar;      
        x0y0[6] = x0y0[0];
        x0y0[7] = -x0y0[1];
        
        return x0y0;
    }
    
    
    public double valorDeYPos(double x){
        
        if ( x > pontos()[0] && x <= xInicio )
            return Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return  ( canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x )); 
        
        else 
            return Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );
        
    }
    
    public double valorDeYNeg(double x){
        
        if ( x > pontos()[0] && x <= xInicio )
            return -Math.sqrt ( raioLuz*raioLuz - ( x - xCentroM )*( x - xCentroM ) );
        
        else if ( x > pontos()[2] && x <= pontos()[0] )
            return -( canal.profundidade + luz / 2 - canal.raioFundo + Math.sqrt ( Math.pow ( canal.raioFundo , 2 ) - x*x )); 
        
        else 
            return -Math.sqrt ( raioLuz*raioLuz - ( x + xCentroM )*( x + xCentroM ) );        
    }    
    
    public double valorDeR(double teta){
         
         if ( Math.tan(teta) > - pontos()[1] / pontos()[0] && Math.tan(teta) < pontos()[1] / pontos()[0] ){            
            
            double termox2 = 1;
            double termox = - 2 * xCentroM * Math.abs(Math.cos(teta));
            double termoIndependente = xCentroM * xCentroM - raioLuz*raioLuz;
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);
            return equacao.raizMaior();           
        }             
                 
         else {
                       
            double termox2 = 1;
            double termox = - 2*yF*Math.abs(Math.sin(teta));
            double termoIndependente = yF*yF - canal.raioFundo*canal.raioFundo; 
            Equacao2Grau equacao = new Equacao2Grau (termox2,termox,termoIndependente);
            return equacao.raizMaior();  
         }        
         
    }
    
}
  */  
    public double getLargura(){
        
        return largura;
        
    }
    
    public static double getXVar(){
        
        return xVar;
    }
    
    public static double getYVar(){
        
        return yVar;
    }
    
    public static double getLuz(){
        
        return luz;
    }
    
    public static double getRaioLuz(){
        
        return raioLuz;
    }
    
    public static double getXCentroM(){
        
        return xCentroM;
    }
    
    public static double getXC(){
        
        return xC;
    }
    
    public static double getYC(){
        
        return yC;
    }
    
    public static CanalQuadrado getCanalQuadrado(){
        
        return canal;
    }
    
    public static double getYF(){
        
        return yF;
    }
    
    
}