package guru.qa.niffler.config;

public interface Config {

  static Config getInstance() {
    return LocalConfig.INSTANCE;
  }

  String frontUrl();
  String registrationUrl();
  String spendJdbcUrl();
  String spendApiUrl();
}
