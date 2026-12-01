package Interactor.LogIn;

public class LogInInputData {
  private final String username;
  private final String password;

  public LogInInputData(String username, String password) {
    this.username = username;
    this.password = password;
  }

  public String getUsername() { return this.username; }

  public String getPassword() { return this.password; }
}
