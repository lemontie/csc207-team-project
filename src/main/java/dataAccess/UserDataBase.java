package dataAccess;
import Interactor.DatabaseConnectionException;
import Interactor.InvalidCredentialsException;
import entity.User;

public interface UserDataBase {
  User getUser(String username, String password) throws DataAccessException,
          DatabaseConnectionException, InvalidCredentialsException;
  void addOutfit(String username, String outfitName) throws DataAccessException,
          DatabaseConnectionException, InvalidCredentialsException;
  void removeOutfit(String username, String outfitName) throws DataAccessException,
          DatabaseConnectionException, InvalidCredentialsException;
  void addProductToOutfit(String username, String outfitName, String productID)
          throws DataAccessException, DatabaseConnectionException, InvalidCredentialsException;
  void removeProductFromOutfit(String username, String outfitName, String productID)
          throws DataAccessException, DatabaseConnectionException, InvalidCredentialsException;
  void signUpUser(String username, String password) throws DataAccessException,
          DatabaseConnectionException, InvalidCredentialsException;
}
