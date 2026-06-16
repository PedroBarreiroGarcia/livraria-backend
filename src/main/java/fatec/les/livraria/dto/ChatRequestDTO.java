package fatec.les.livraria.dto;

public class ChatRequestDTO {
    private String mensagem;
    private Long clientId;

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
}