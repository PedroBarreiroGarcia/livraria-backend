package fatec.les.livraria.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PopulaBancoLivraria {

    static class Livro {
        int id;
        String titulo;
        double preco;
        int idCategoria;

        public Livro(int id, String titulo, double preco, int idCategoria) {
            this.id = id;
            this.titulo = titulo;
            this.preco = preco;
            this.idCategoria = idCategoria;
        }
    }

    static class ClienteEndereco {
        int idCliente;
        int idEndereco;

        public ClienteEndereco(int idCliente, int idEndereco) {
            this.idCliente = idCliente;
            this.idEndereco = idEndereco;
        }
    }

    public static void main(String[] args) {
        System.out.println("====== INICIANDO POPULAÇÃO DE VENDAS EM MASSA (JDBC) ======");

        List<Livro> livros = new ArrayList<>();

        livros.add(new Livro(1, "Dom Casmurro", 45.50, 1));
        livros.add(new Livro(4, "Memórias Póstumas de Brás Cubas", 35.00, 1));
        livros.add(new Livro(9, "O Cortiço", 29.90, 1));

        livros.add(new Livro(2, "O Iluminado", 89.90, 2));
        livros.add(new Livro(6, "Drácula", 79.90, 2));
        livros.add(new Livro(8, "IT: A Coisa", 99.90, 2));
        livros.add(new Livro(15, "O Homem de Giz", 42.90, 2));
        livros.add(new Livro(16, "A Garota no Trem", 47.90, 2));
        livros.add(new Livro(17, "E Não Sobrou Nenhum", 39.90, 2));
        livros.add(new Livro(18, "O Vilarejo", 34.90, 2));
        livros.add(new Livro(29, "O Iluminado (Edição Especial)", 64.90, 2));

        livros.add(new Livro(3, "Java Efetivo", 120.00, 3));
        livros.add(new Livro(5, "Código Limpo", 110.00, 3));
        livros.add(new Livro(7, "Arquitetura Limpa", 115.00, 3));
        livros.add(new Livro(19, "Refatoração: Aperfeiçoando o Design de Códigos", 129.90, 3));
        livros.add(new Livro(20, "O Codificador Limpo", 69.90, 3));
        livros.add(new Livro(21, "Entendendo Algoritmos", 59.90, 3));
        livros.add(new Livro(22, "Arquitetura de Software Moderna", 98.00, 3));
        livros.add(new Livro(30, "Código Limpo", 89.90, 3));

        livros.add(new Livro(10, "O Hobbit", 59.90, 4));
        livros.add(new Livro(11, "O Nome do Vento", 64.90, 4));
        livros.add(new Livro(12, "O Senhor dos Anéis: A Sociedade do Anel", 79.90, 4));

        livros.add(new Livro(13, "Duna", 84.90, 6));
        livros.add(new Livro(14, "Neuromancer", 54.90, 6));
        livros.add(new Livro(28, "Matéria Escura", 49.90, 6));

        livros.add(new Livro(23, "Steve Jobs", 69.90, 7));
        livros.add(new Livro(24, "Elon Musk: Como o CEO bilionário está moldando o futuro", 59.90, 7));

        livros.add(new Livro(27, "Pai Rico, Pai Pobre", 44.90, 8));

        livros.add(new Livro(25, "Hábitos Atômicos", 56.80, 9));
        livros.add(new Livro(26, "O Poder do Hábito", 54.90, 9));

        List<ClienteEndereco> vinculos = new ArrayList<>();
        vinculos.add(new ClienteEndereco(1, 2));
        vinculos.add(new ClienteEndereco(4, 10));
        vinculos.add(new ClienteEndereco(5, 11));
        vinculos.add(new ClienteEndereco(6, 12));
        vinculos.add(new ClienteEndereco(7, 13));
        vinculos.add(new ClienteEndereco(8, 14));
        vinculos.add(new ClienteEndereco(9, 15));
        vinculos.add(new ClienteEndereco(10, 16));
        vinculos.add(new ClienteEndereco(11, 17));
        vinculos.add(new ClienteEndereco(12, 18));

        String sqlOrder = "INSERT INTO orders (client_id, address_id, total_value, shipping_cost, status, order_date) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO order_items (order_id, book_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtItem = conn.prepareStatement(sqlItem)) {

                Random random = new Random();

                LocalDateTime dataCorrente = LocalDateTime.of(2025, 1, 1, 0, 0);
                LocalDateTime dataLimite = LocalDateTime.of(2026, 5, 24, 23, 59); // Data limite segura

                int totalPedidos = 0;
                int totalItens = 0;

                System.out.println("Processando linha do tempo e gerando compras...");

                while (dataCorrente.isBefore(dataLimite)) {
                    int qtdPedidosHoje = random.nextInt(3) + 1;

                    for (int i = 0; i < qtdPedidosHoje; i++) {
                        ClienteEndereco vinculoAleatorio = vinculos.get(random.nextInt(vinculos.size()));
                        Livro livroAleatorio = livros.get(random.nextInt(livros.size()));

                        int quantidade = random.nextInt(3) + 1;
                        double frete = 15.00;
                        double valorTotalPedido = (livroAleatorio.preco * quantidade) + frete;

                        LocalDateTime dataPedidoComHora = dataCorrente.withHour(random.nextInt(14) + 8)
                                .withMinute(random.nextInt(60));

                        stmtOrder.setInt(1, vinculoAleatorio.idCliente);
                        stmtOrder.setInt(2, vinculoAleatorio.idEndereco);
                        stmtOrder.setDouble(3, valorTotalPedido);
                        stmtOrder.setDouble(4, frete);
                        stmtOrder.setString(5, "ENTREGUE");
                        stmtOrder.setTimestamp(6, Timestamp.valueOf(dataPedidoComHora));

                        stmtOrder.executeUpdate();
                        totalPedidos++;

                        ResultSet rsKeys = stmtOrder.getGeneratedKeys();
                        int orderIdGerado = 0;
                        if (rsKeys.next()) {
                            orderIdGerado = rsKeys.getInt(1);
                        }

                        stmtItem.setInt(1, orderIdGerado);
                        stmtItem.setInt(2, livroAleatorio.id);
                        stmtItem.setInt(3, quantidade);
                        stmtItem.setDouble(4, livroAleatorio.preco);

                        stmtItem.addBatch();
                        totalItens++;

                        if (totalItens % 50 == 0) {
                            stmtItem.executeBatch();
                        }
                    }

                    dataCorrente = dataCorrente.plusDays(1);
                }

                stmtItem.executeBatch();

                conn.commit();

                System.out.println("\n=======================================================");
                System.out.println(" BASE POPULADA COM SUCESSO VIA JDBC!");
                System.out.println(" -> " + totalPedidos + " Registros inseridos de forma permanente em 'orders'.");
                System.out.println(" -> " + totalItens + " Registros vinculados inseridos em 'order_items'.");
                System.out.println("=======================================================");

            } catch (Exception e) {
                conn.rollback();
                System.err.println("Erro crítico na execução da carga de dados. Efetuado Rollback.");
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}