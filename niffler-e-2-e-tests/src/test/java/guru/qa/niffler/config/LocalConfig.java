package guru.qa.niffler.config;

enum LocalConfig implements Config {
    INSTANCE;

    @Override
    public String frontUrl() {
        return "http://localhost:3000/";
    }

    @Override
    public String registrationUrl() {
        return "http://localhost:9000/register";
    }

    @Override
    public String spendJdbcUrl() {
        return "jdbc:postgresql://localhost:5432/niffler-spend";
    }

    @Override
    public String spendApiUrl() {
        return "http://localhost:8093/";
    }
}
