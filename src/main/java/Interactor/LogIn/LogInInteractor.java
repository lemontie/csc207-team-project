package Interactor.LogIn;

import Interactor.DatabaseConnectionException;
import Interactor.InvalidCredentialsException;
import dataAccess.DataAccessException;
import dataAccess.UserDataBase;
import dataAccess.SessionDataBase;
import entity.User;

public class LogInInteractor implements LogInInputBoundary {

  private final UserDataBase userDataBase;
  private final SessionDataBase sessionDataBase;
  private final LogInOutputBoundary presenter;

  public LogInInteractor(UserDataBase userDataBase, SessionDataBase sessionDataBase, LogInOutputBoundary presenter) {
    this.userDataBase = userDataBase;
    this.sessionDataBase = sessionDataBase;
    this.presenter = presenter;
  }

  @Override
  public void execute(LogInInputData input) {
    User user = null;
    try{
      user = userDataBase.getUser(input.getUsername(), input.getPassword());
      if (user != null) {
        String generatedToken = "";
        try {
          generatedToken = sessionDataBase.createSession(user.getUsername());
          LogInOutputData output = new LogInOutputData(generatedToken);
          this.presenter.prepareSuccessView(output);
        } catch (DatabaseConnectionException e) {
          this.presenter.prepareFailView("We are having trouble connecting to our servers. Please try again later.");
        }
      }
    } catch (DataAccessException e) {
      this.presenter.prepareFailView("Incorrect username or password.");
    } catch (DatabaseConnectionException e) {
      this.presenter.prepareFailView("We are having trouble connecting to our servers. Please try again later.");
    } catch (InvalidCredentialsException e) {
      this.presenter.prepareFailView("Please don't leave any field empty.");
    }
  }
}
