package fatec.les.livraria.service.client;

import fatec.les.livraria.dao.client.TransactionDAO;
import fatec.les.livraria.dao.client.ClientDAO;
import fatec.les.livraria.model.client.Transaction;
import fatec.les.livraria.model.client.Client;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionService {

    private TransactionDAO transactionDAO = new TransactionDAO();
    private ClientDAO clientDAO = new ClientDAO();

    public void processPurchase(Transaction transaction) throws Exception {
        if (transaction.getValue() <= 0) {
            throw new Exception("Transaction value must be greater than zero.");
        }
        if (transaction.getTransactionDate() == null) {
            transaction.setTransactionDate(LocalDateTime.now());
        }

        transactionDAO.save(transaction);

        updateCustomerRanking(transaction.getClientId(), transaction.getValue());
    }

    public List<Transaction> getClientHistory(int clientId) throws Exception {
        return transactionDAO.listByClientId(clientId);
    }

    private void updateCustomerRanking(int clientId, double purchaseValue) throws Exception {

        Client client = clientDAO.findById(clientId);

        if (client != null) {
            int pointsEarned = (int) (purchaseValue / 100);

            int newRanking = client.getRanking() + pointsEarned;

            if (pointsEarned > 0) {
                clientDAO.updateRanking(clientId, newRanking);
            }
        } else {
            throw new Exception("Cannot update ranking: Client not found.");
        }
    }
}
