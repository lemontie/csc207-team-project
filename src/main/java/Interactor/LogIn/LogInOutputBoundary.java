package Interactor.LogIn;

public interface LogInOutputBoundary {
  void prepareSuccessView(LogInOutputData output);
  void prepareFailView(String message);
}
