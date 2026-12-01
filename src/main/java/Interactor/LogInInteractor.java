package Interactor;

import Interactor.LogInInputBoundary;
import dataAccess.DataAccessException;
import dataAccess.UserDataBase;
import dataAccess.SessionDataBase;
import entity.User;

public class LogInInteractor implements LogInInputBoundary {

  private UserDataBase userDataBase;
  private SessionDataBase sessionDataBase;
  private LogInOutputBoundary presenter;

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
    } catch (DataAccessException e) {
      System.out.println(e.getMessage());
    }
    if (user != null) {
      String generatedToken = sessionDataBase.createSession(user.getUsername());
      LogInOutputData output = new LogInOutputData(generatedToken);
      this.presenter.prepareSuccessView(output);
    }
  }
}
