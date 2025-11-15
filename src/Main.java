
public class Main {
    public static void main(String[] args) {
            
        if (DB.conetSemTabela()) {

            if(!DB.exiteEstabelecimento()){

                new EstabelecimentoDAO(DB.getConnection());

            }else{
                if (DB.existeUser()) {
                    
                    new LoginFrame();
                
                 }else{
                    new AdminCreation();
                }
            }

        }
    }
}