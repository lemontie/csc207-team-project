package entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class User {

  public static final String SAVED = "Saved";

  private final String username;
  private final HashMap<String, HashSet<String>> outfitList;

  /**
   * Creates a user with the given username and a copy of the given outfits.
   * Add "Saved" outfit if the given outfits do not already include one.
   *
   * @param username the user's username
   * @param outfitList a map from outfit name to the IDs of the products in that outfit
   */
  private User(String username, HashMap<String, HashSet<String>> outfitList) {
    this.username = username;
    this.outfitList = new HashMap<>();
    for (Map.Entry<String, HashSet<String>> entry : outfitList.entrySet()) {
      this.outfitList.put(entry.getKey(), new HashSet<>(entry.getValue()));
    }
    this.outfitList.putIfAbsent(SAVED, new HashSet<>());
  }

  public static User register(String username) {
    return new User(username, new HashMap<>());
  }

  public static User reconstitute(String username, HashMap<String, HashSet<String>> items) {
    return new User(username, new HashMap<>(items));
  }

  public String getUsername() {
    return this.username;
  }

  /**
   * Checks whether a product is saved.
   *
   * @param productID the ID of the product to look for
   * @return true if the product is saved, false otherwise
   */
  public boolean productIsSaved(String productID) {
    return outfitContainsProduct(SAVED, productID);
  }

  /**
   * Checks the product is in the outfit.
   *
   * @param outfitName the name of the outfit to look into
   * @param productID the ID of the product to look for
   * @return true if the product is in the outfit, false otherwise
   * @throws IllegalArgumentException if no such outfit exists
   */
  public boolean outfitContainsProduct(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    return outfit.contains(productID);
  }

  /**
   * Returns the IDs of the saved products.
   *
   * @return a copy of the set of saved product IDs; changes to it do not affect this user
   */
  public HashSet<String> getSavedItemIDs() {
    return getOutfitItemIds(SAVED);
  }

  /**
   * Returns the IDs of products in the given outfit.
   *
   * @param outfitName the name of the outfit to look into
   * @return a copy of the set of this outfit's product IDs; changes to it do not affect this user
   * @throws IllegalArgumentException if no such outfit exists
   */
  public HashSet<String> getOutfitItemIds(String outfitName) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    return new HashSet<>(outfit);
  }

  /**
   * Adds a product to an outfit. Adding a product that is already in the outfit has no effect.
   *
   * @param outfitName the name of the outfit to add into
   * @param productID the ID of the product to add
   * @throws IllegalArgumentException if no such outfit exists
   */
  public void addProductToOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.add(productID);
  }

  /**
   * Removes a product from an outfit. Removing a product that is not in the outfit has no effect.
   *
   * @param outfitName the name of the outfit to remove from
   * @param productID the ID of the product to remove
   * @throws IllegalArgumentException if no such outfit exists
   */
  public void removeProductFromOutfit(String outfitName, String productID) {
    HashSet<String> outfit = outfitList.get(outfitName);
    if (outfit == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
    outfit.remove(productID);
  }

  /**
   * Saves a product.
   *
   * @param productID the ID of the product being saved
   */
  public void saveProduct(String productID) {
    addProductToOutfit(SAVED, productID);
  }

  /**
   * Unsaves a product.
   *
   * @param productID the ID of the product being unsaved
   */
  public void unsaveProduct(String productID) {
    removeProductFromOutfit(SAVED, productID);
  }

  /**
   * Adds a new, empty outfit.
   *
   * @param outfitName the name of the outfit being added
   * @throws IllegalArgumentException if outfit already exists
   */
  public void addOutfit(String outfitName) {
    if (outfitList.containsKey(outfitName)) {
      throw new IllegalArgumentException("Outfit already exists: " + outfitName);
    }
    outfitList.put(outfitName, new HashSet<>());
  }

  /**
   * Removes an outfit and the product IDs in it. The "Saved" outfit cannot be removed.
   *
   * @param outfitName the name of the outfit being removed
   * @throws IllegalArgumentException if it is Saved outfit or no such outfit exists
   */
  public void removeOutfit(String outfitName) {
    if (SAVED.equals(outfitName)) {
      throw new IllegalArgumentException("The Saved outfit cannot be removed");
    }
    if (outfitList.remove(outfitName) == null) {
      throw new IllegalArgumentException("No such outfit: " + outfitName);
    }
  }

  /**
   * Returns the names of this user's outfits.
   *
   * @return a copy of the set of outfit names; changes to it do not affect this user
   */
  public HashSet<String> getOutfitNames() {
    return new HashSet<>(outfitList.keySet());
  }
}
