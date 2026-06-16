package fatec.les.livraria.service.client;

import fatec.les.livraria.dao.client.CreditCardDAO;
import fatec.les.livraria.model.client.CreditCard;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CreditCardService {

    private CreditCardDAO cardDAO = new CreditCardDAO();

    public void add(CreditCard card) throws Exception {
        validateCardData(card);

        List<CreditCard> existingCards = cardDAO.findByClientId(card.getClientId());

        if (existingCards.isEmpty()) {
            card.setPreferential(true);
        } else {
            if (card.isPreferential()) {
                if (cardDAO.hasPreferentialCard(card.getClientId())) {
                    throw new Exception("O cliente já possui um cartão preferencial.");
                }
            }
        }

        cardDAO.save(card);
    }

    public void update(CreditCard card) throws Exception {
        validateCardData(card);

        if (card.isPreferential()) {
            cardDAO.clearPreferential(card.getClientId());
        } else {
            List<CreditCard> all = cardDAO.findByClientId(card.getClientId());
            boolean isTheOnlyOne = all.size() == 1;
            if (isTheOnlyOne) card.setPreferential(true);
        }

        cardDAO.update(card);
    }

    public List<CreditCard> listByClientId(int clientId) throws Exception {
        return cardDAO.findByClientId(clientId);
    }

    public void delete(int cardId) throws Exception {
        cardDAO.delete(cardId);
    }

    public CreditCard findById(int id) throws Exception {
        return cardDAO.findById(id);
    }

    private void validateCardData(CreditCard card) throws Exception {
        if (card.getCardNumber() == null || !card.getCardNumber().matches("^\\d{16}$")) {
            throw new Exception("Invalid Card Number. Must contain exactly 16 digits.");
        }

        if (card.getSecurityCode() == null || !card.getSecurityCode().matches("^\\d{3}$")) {
            throw new Exception("Invalid Security Code (CVV). Must contain 3 digits.");
        }

        if (card.getCardHolderName() == null || card.getCardHolderName().trim().length() < 2) {
            throw new Exception("Invalid Card Holder Name. Minimum 2 characters required.");
        }

        if (card.getCardBrand() == null || card.getCardBrand().trim().isEmpty()) {
            throw new Exception("Card Brand is mandatory.");
        }
    }

    private CreditCard getPreferentialCard(int clientId) throws Exception {
        List<CreditCard> cards = cardDAO.findByClientId(clientId);
        for (CreditCard c : cards) {
            if (c.isPreferential()) return c;
        }
        return null;
    }
}