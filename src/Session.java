
public class Session {
    private static int id;
    private static String name;
    private static String nivel_acesso;
    private static String nr_bi;
    private static String email;

    public static void session(int user_id, String user_name,String user_bi, String user_email, String user_level){
        id = user_id;
        name = user_name;
        nivel_acesso = user_level;
        nr_bi = user_bi;
        email = user_email;
    }

    //deleta a secao
    public static void deleteSession(){
        System.out.println("ID: "+id);
        System.out.print("Cargo: "+nivel_acesso);
        DB.deleteSession(id);
    }

    //getters

    public static int getId(){
        return id;
    }

    public static String getName(){

        return name;
    }

    public static String getNivel(){

        return nivel_acesso;
    }

    public static String getNr_bi(){

        return nr_bi;
    }

    public static String getEmail(){

        return email;
    }
}
