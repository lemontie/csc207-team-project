package Interactor.LogOut;

import dataAccess.DatabaseConnectionException;
import dataAccess.DataAccessException;
import dataAccess.SessionDataBase;

public class LogOutInteractor implements LogOutInputBoundary {
  private final SessionDataBase sessionDataBase;
  private final LogOutOutputBoundary presenter;

  public LogOutInteractor(SessionDataBase sessionDataBase, LogOutOutputBoundary presenter) {
    this.sessionDataBase = sessionDataBase;
    this.presenter = presenter;
  }

  @Override
  public void execute(LogOutInputData input) {
    String sessionToken = input.getSessionToken();
    try {
      sessionDataBase.deleteSession(sessionToken);
      this.presenter.prepareSuccessView();
    } catch(DataAccessException e) {
      this.presenter.prepareFailView("Your session doesn't exist.");
    } catch (DatabaseConnectionException e) {
      this.presenter.prepareFailView("We are having trouble connecting to our servers. Please try again later.");
    }
  }
}
