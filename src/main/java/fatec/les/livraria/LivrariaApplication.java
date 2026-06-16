package fatec.les.livraria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LivrariaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LivrariaApplication.class, args);

        System.out.println("=======================================");
        System.out.println("  LIVRARIA API RODANDO COM SUCESSO!    ");
        System.out.println("  Acesse: http://localhost:8080        ");
        System.out.println("=======================================");
    }
}