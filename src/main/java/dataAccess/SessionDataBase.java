package dataAccess;

import entity.User;
import Interactor.DatabaseConnectionException;

public interface SessionDataBase {
  String createSession(String username) throws DatabaseConnectionException;
  boolean validateSession(String sessionToken) throws DatabaseConnectionException;
  void deleteSession(String sessionToken) throws DatabaseConnectionException, DataAccessException;
}
