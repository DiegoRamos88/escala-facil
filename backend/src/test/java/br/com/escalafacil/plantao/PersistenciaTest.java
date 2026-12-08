package br.com.escalafacil.plantao;
import org.junit.jupiter.api.Test;
import org.flywaydb.core.Flyway;
import java.sql.DriverManager;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
class PersistenciaTest {
 @Test void migraSchemaEProtegeAuditoria() throws Exception {
  String url=System.getenv("TEST_DB_URL");
  assertNotNull(url,"Configure TEST_DB_URL para executar a integração");
  String user=System.getenv("TEST_DB_USER"), pass=System.getenv("TEST_DB_PASSWORD");
  Flyway.configure().dataSource(url,user,pass).load().migrate();
  try(var con=DriverManager.getConnection(url,user,pass); var s=con.createStatement()) {
   con.setAutoCommit(false);
   try {
    s.executeUpdate("INSERT INTO organizacao(nome) VALUES ('Equipe fictícia')");
    s.executeUpdate("INSERT INTO usuario(organizacao_id,nome,email,senha_hash,perfil) SELECT id,'Teste Pessoa','teste@example.invalid','hash-ficticio','CUIDADOR' FROM organizacao WHERE nome='Equipe fictícia'");
    s.executeUpdate("INSERT INTO escala(organizacao_id,mes) SELECT id,'2026-12-01' FROM organizacao WHERE nome='Equipe fictícia'");
    s.executeUpdate("INSERT INTO evento_auditoria(organizacao_id,autor_id,escala_id,tipo,novo) SELECT u.organizacao_id,u.id,e.id,'PUBLICACAO','{}'::jsonb FROM usuario u JOIN escala e ON e.organizacao_id=u.organizacao_id WHERE u.email='teste@example.invalid'");
    assertThrows(SQLException.class,()->s.executeUpdate("UPDATE evento_auditoria SET tipo='ALTERADO' WHERE autor_id IN (SELECT id FROM usuario WHERE email='teste@example.invalid')"));
   } finally { con.rollback(); }
  }
 }
}
