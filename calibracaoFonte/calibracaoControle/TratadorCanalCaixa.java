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

public class TratadorCanalCaixa implements ActionListener {
    
    /*Essa classe armazena os dados introduzidos
     *para o canal caixa e abre um novo painel,
     *onde será perguntado ao usuário as demais
     *informações necessárias para o cálculo do
     *alargamento e esforços do passe.     
     */
    
    private static double  larguraFundoCaixa, larguraBaseCaixa, profundidadeCaixa, raioCaixa;    
    private static Canal canal;    
    private  static DadosFisicosPasse escolha1;
    
    /** Creates a new instance of TratadorCanalCaixa */
    public TratadorCanalCaixa() {
    }
    
    public void actionPerformed ( ActionEvent e ){
        
        try {
            
        
        larguraFundoCaixa = Double.parseDouble(TratadorEscolhaPasse.getJanela11().getLarguraFundoCaixaText());
        larguraBaseCaixa = Double.parseDouble(TratadorEscolhaPasse.getJanela11().getLarguraBaseCaixaText());
        profundidadeCaixa = Double.parseDouble(TratadorEscolhaPasse.getJanela11().getProfundidadeCaixaText());
        raioCaixa = Double.parseDouble(TratadorEscolhaPasse.getJanela11().getRaioCaixaText());
        
        canal = new CanalCaixa ( profundidadeCaixa, larguraFundoCaixa, larguraBaseCaixa, raioCaixa );        
       
        
           if ( escolha1 == null && TratadorCanalRedondo.getEscolha() == null 
                && TratadorCanalOval.getEscolha() == null && TratadorCanalLosango.getEscolha() == null)       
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