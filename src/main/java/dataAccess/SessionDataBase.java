package dataAccess;

import entity.User;

public interface SessionDataBase {
  String createSession(String username);
  boolean validateSession(String sessionToken);
  void deleteSession(String sessionToken);
}
