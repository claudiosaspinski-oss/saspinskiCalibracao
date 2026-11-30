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

package calibracaoControle;

import javax.swing.*;
import java.awt.event.*;
import calibracaoModelo.*;

public class TratadorCanalLosango implements ActionListener{
    
    /*Essa classe armazena os dados introduzidos
     *para o canal losângo e abre um novo painel,
     *onde será perguntado ao usuário as demais
     *informações necessárias para o cálculo do
     *alargamento e esforços do passe.     
     */
    
    private static double  anguloCanalLosango, profundidadeCanalLosango, raioCanalLosango;
    
    private static Canal canal;    
    private static DadosFisicosPasse escolha1;
    
    /** Creates a new instance of TratadorCanalLosango */
    public TratadorCanalLosango() {
    }
    
     public void actionPerformed ( ActionEvent e ){
        
        try {
            
        
               anguloCanalLosango = Double.parseDouble(TratadorEscolhaPasse.getJanela14().getAnguloCanalLosangoText());
               profundidadeCanalLosango = Double.parseDouble(TratadorEscolhaPasse.getJanela14().getProfundidadeCanalLosangoText());
               raioCanalLosango = Double.parseDouble(TratadorEscolhaPasse.getJanela14().getRaioCanalLosangoText());
               
               canal = new CanalQuadrado ( profundidadeCanalLosango, raioCanalLosango, anguloCanalLosango ); 
               
          if ( escolha1 == null && TratadorCanalRedondo.getEscolha() == null 
                && TratadorCanalOval.getEscolha() == null && TratadorCanalCaixa.getEscolha() == null)      
           escolha1 = new DadosFisicosPasse(); 
           
        }
        
       catch ( NumberFormatException numberFormatException ) {
               
               JOptionPane.showMessageDialog(null,"use ponto como separador decimal","Preencha todos os campos",JOptionPane.ERROR_MESSAGE);
           }
            
            
        }
     
     public static Canal getCanal(){
        
        return canal;
        
    }
     
     public static DadosFisicosPasse getEscolha(){
        
        return escolha1;
    }
    
}