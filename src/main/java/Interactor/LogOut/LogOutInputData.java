package Interactor.LogOut;

public class LogOutInputData {
  private final String sessionToken;
  public LogOutInputData(String sessionToken) { this.sessionToken = sessionToken; }
  public String getSessionToken() { return this.sessionToken; }
}
