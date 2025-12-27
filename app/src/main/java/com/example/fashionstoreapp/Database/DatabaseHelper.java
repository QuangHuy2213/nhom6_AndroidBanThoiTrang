package com.example.fashionstoreapp.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.fashionstoreapp.Model.Cart;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.Model.Order_Item;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.Model.ProductImage;
import com.example.fashionstoreapp.Model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

	private static final String DB_NAME = "fashion_store.db";
	private static final int DB_VERSION = 3;

	public DatabaseHelper(@Nullable Context context) {
		super(context, DB_NAME, null, DB_VERSION);
	}

	@Override
	public void onCreate(SQLiteDatabase db) {
		// users
		db.execSQL("CREATE TABLE users (id TEXT PRIMARY KEY, " +
					"username TEXT, password TEXT, fullname TEXT, email TEXT, avatar TEXT, phone TEXT, address TEXT, role TEXT NOT NULL DEFAULT 'user')");
		// categories
		db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY, name TEXT NOT NULL, image TEXT)");
		// products
		db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY, name TEXT NOT NULL, description TEXT, sold INTEGER DEFAULT 0, is_active INTEGER DEFAULT 1, " +
				"is_selling INTEGER DEFAULT 1, created_at INTEGER, price INTEGER, quantity INTEGER, category_id INTEGER, image TEXT, FOREIGN KEY(category_id) REFERENCES categories(id))");
		// cart
		db.execSQL("CREATE TABLE cart (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, product_id INTEGER, count INTEGER, " +
				"FOREIGN KEY(user_id) REFERENCES users(id), FOREIGN KEY(product_id) REFERENCES products(id))");
		// orders (simplified)
		db.execSQL("CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, fullname TEXT, phone TEXT, " +
				"address TEXT, payment_method TEXT, status TEXT DEFAULT 'Đang xử lý', created_at INTEGER, FOREIGN KEY(user_id) REFERENCES users(id))");

		seedInitialData(db);
	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		if (oldVersion < 2) {
			try {
				db.execSQL("ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'user'");
			} catch (Exception ignore) {
			}
		}
		if (oldVersion < 3) {
			try {

				Cursor cursor = db.rawQuery("PRAGMA table_info(orders)", null);
				boolean hasStatus = false;
				if (cursor != null) {
					while (cursor.moveToNext()) {
						String columnName = cursor.getString(1);
						if ("status".equals(columnName)) {
							hasStatus = true;
							break;
						}
					}
					cursor.close();
				}
				if (!hasStatus) {
					db.execSQL("ALTER TABLE orders ADD COLUMN status TEXT DEFAULT 'Đang xử lý'");
				}
			} catch (Exception ignore) {
			}
		}

		Cursor c = db.rawQuery("SELECT id FROM users WHERE id = ?", new String[]{"admin"});
		try {
			if (!c.moveToFirst()) {
				ContentValues admin = new ContentValues();
				admin.put("id", "admin");
				admin.put("username", "admin");
				admin.put("password", "123456");
				admin.put("fullname", "Administrator");
				admin.put("email", "admin@example.com");
				admin.put("avatar", "");
				admin.put("phone", "0123456789");
				admin.put("address", "Admin Address");
				admin.put("role", "admin");
				db.insert("users", null, admin);
			}
		} finally {
			c.close();
		}
	}

	private void seedInitialData(SQLiteDatabase db) {

		ContentValues admin = new ContentValues();
		admin.put("id", "admin");
		admin.put("username", "admin");
		admin.put("password", "123456");
		admin.put("fullname", "Administrator");
		admin.put("email", "admin@example.com");
		admin.put("avatar", "");
		admin.put("phone", "0123456789");
		admin.put("address", "Admin Address");
		admin.put("role", "admin");
		db.insert("users", null, admin);


		ContentValues u = new ContentValues();
		u.put("id", "demo");
		u.put("username", "demo");
		u.put("password", "123456");
		u.put("fullname", "Demo User");
		u.put("email", "demo@example.com");
		u.put("avatar", "");
		u.put("phone", "0123456789");
		u.put("address", "123 Demo Street");
		u.put("role", "user");
		db.insert("users", null, u);

		// categories
		ContentValues c1 = new ContentValues(); c1.put("id", 1); c1.put("name", "Shirts"); c1.put("image", ""); db.insert("categories", null, c1);
		ContentValues c2 = new ContentValues(); c2.put("id", 2); c2.put("name", "Pants"); c2.put("image", ""); db.insert("categories", null, c2);
		ContentValues c3 = new ContentValues(); c3.put("id", 3); c3.put("name", "Shoes"); c3.put("image", ""); db.insert("categories", null, c3);

		long now = System.currentTimeMillis();
		// products
		insertProduct(db, 101, "Oxford Shirt", "Classic oxford", 50, 1, 1, now - 86400000L, 299000, 100, 1, "https://drive.google.com/uc?export=view&id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs");
		insertProduct(db, 102, "Linen Shirt", "Light linen", 35, 1, 1, now - 43200000L, 349000, 80, 1, "https://drive.google.com/uc?export=view&id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs");
		insertProduct(db, 201, "Chino Pants", "Slim fit", 80, 1, 1, now - 172800000L, 499000, 60, 2, "https://drive.google.com/uc?export=view&id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs");
		insertProduct(db, 301, "Running Shoes", "Lightweight", 120, 1, 1, now - 21600000L, 899000, 40, 3, "https://drive.google.com/uc?export=view&id=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs");
	}

	private void insertProduct(SQLiteDatabase db, int id, String name, String description, int sold, int isActive, int isSelling, long createdAt, int price, int quantity, int categoryId, String image) {
		ContentValues p = new ContentValues();
		p.put("id", id);
		p.put("name", name);
		p.put("description", description);
		p.put("sold", sold);
		p.put("is_active", isActive);
		p.put("is_selling", isSelling);
		p.put("created_at", createdAt);
		p.put("price", price);
		p.put("quantity", quantity);
		p.put("category_id", categoryId);
		p.put("image", image);
		db.insert("products", null, p);
	}

	private boolean ensureOrderStatusColumn(SQLiteDatabase db) {
		if (db == null) {
			return false;
		}
		Cursor pragmaCursor = null;
		boolean hasStatusColumn = false;
		try {
			pragmaCursor = db.rawQuery("PRAGMA table_info(orders)", null);
			while (pragmaCursor != null && pragmaCursor.moveToNext()) {
				String columnName = pragmaCursor.getString(1);
				if ("status".equals(columnName)) {
					hasStatusColumn = true;
					break;
				}
			}
		} catch (Exception ignored) {
		} finally {
			if (pragmaCursor != null) {
				pragmaCursor.close();
			}
		}

		if (!hasStatusColumn) {
			try {
				db.execSQL("ALTER TABLE orders ADD COLUMN status TEXT DEFAULT 'Đang xử lý'");
				hasStatusColumn = true;
			} catch (Exception ignored) {

			}
		}
		return hasStatusColumn;
	}

	public List<Category> getAllCategories() {
		List<Category> categories = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT id, name, image FROM categories", null);
		try {
			while (cursor.moveToNext()) {
				Category category = new Category(
						cursor.getInt(0),
						cursor.getString(1),
						cursor.getString(2),
						new ArrayList<>()
				);
				categories.add(category);
			}
		} finally {
			cursor.close();
		}
		return categories;
	}

	public List<Product> getNewProducts() {

		return queryProducts("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p ORDER BY p.created_at DESC LIMIT 10");
	}

	public List<Product> getBestSellers() {
		return queryProducts("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p ORDER BY p.sold DESC LIMIT 10");
	}

	public List<Product> searchProducts(String query) {
		String like = "%" + query + "%";
		return queryProducts("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p WHERE p.name LIKE ? OR p.description LIKE ?", new String[]{like, like});
	}

	public List<Product> getProductsByCategory(int categoryId) {
		return queryProducts("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p WHERE p.category_id = ?", new String[]{String.valueOf(categoryId)});
	}

	private List<Product> queryProducts(String sql) {
		return queryProducts(sql, null);
	}

	private List<Product> queryProducts(String sql, String[] args) {
		List<Product> products = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery(sql, args);
		try {
			while (cursor.moveToNext()) {
				Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
				product.setId(cursor.getInt(0));
				product.setProduct_Name(cursor.getString(1));
				product.setDescription(cursor.getString(2));
				product.setSold(cursor.getInt(3));
				product.setIs_Active(cursor.getInt(4));
				product.setIs_Selling(cursor.getInt(5));
				product.setPrice(cursor.getInt(7));
				product.setQuantity(cursor.getInt(8));
				// category minimal
				Category category = new Category(cursor.getInt(9), null, null, new ArrayList<>());
				product.setCategory(category);
				
				// Create ProductImage list from image field
                String imageUrl = cursor.getString(10); // image field
				List<ProductImage> productImages = new ArrayList<>();
				if (imageUrl != null && !imageUrl.isEmpty()) {
                    ProductImage productImage = new ProductImage(0, imageUrl, product);
					productImages.add(productImage);
				}
				product.setProductImage(productImages);
				
				products.add(product);
			}
		} finally {
			cursor.close();
		}
		return products;
	}

	public List<Cart> getCartByUser(String userId) {
		List<Cart> carts = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		String sql = "SELECT c.id, c.count, p.id, p.name, p.description, p.price, p.quantity, p.sold, p.category_id, p.image FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id = ?";
		Cursor cursor = db.rawQuery(sql, new String[]{userId});
		try {
			while (cursor.moveToNext()) {
				Cart cart = new Cart();
				cart.setId(cursor.getInt(0));
				cart.setCount(cursor.getInt(1));
				Product p = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
				p.setId(cursor.getInt(2));
				p.setProduct_Name(cursor.getString(3));
				p.setDescription(cursor.getString(4));
				p.setPrice(cursor.getInt(5));
				p.setQuantity(cursor.getInt(6));
				p.setSold(cursor.getInt(7));
				p.setCategory(new Category(cursor.getInt(8), null, null, new ArrayList<>()));
				

				String imageUrl = cursor.getString(9);
				List<ProductImage> productImages = new ArrayList<>();
				if (imageUrl != null && !imageUrl.isEmpty()) {
					ProductImage productImage = new ProductImage(0, imageUrl, p);
					productImages.add(productImage);
				}
				p.setProductImage(productImages);
				
				cart.setProduct(p);
				carts.add(cart);
			}
		} finally {
			cursor.close();
		}
		return carts;
	}

	public User loginWithUsernamePassword(String username, String password) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT id, username, fullname, email, avatar, phone, address, role FROM users WHERE username = ? AND password = ?", new String[]{username, password});
		try {
			if (cursor.moveToFirst()) {
				User u = new User();
				u.setId(cursor.getString(0));
				u.setUser_Name(cursor.getString(2));
				u.setEmail(cursor.getString(3));
				u.setAvatar(cursor.getString(4));
				u.setPhone_Number(cursor.getString(5));
				u.setAddress(cursor.getString(6));
				u.setRole(cursor.getString(7));
				return u;
			}
			return null;
		} finally {
			cursor.close();
		}
	}

	public long placeOrder(String userId, String fullname, String phone, String address, String paymentMethod) {
		SQLiteDatabase db = getWritableDatabase();
		ensureOrderStatusColumn(db);
		db.beginTransaction();
		try {
			// Create order
			ContentValues values = new ContentValues();
			values.put("user_id", userId);
			values.put("fullname", fullname);
			values.put("phone", phone);
			values.put("address", address);
			values.put("payment_method", paymentMethod);
			values.put("status", "Đang xử lý");
			values.put("created_at", System.currentTimeMillis());
			long orderId = db.insert("orders", null, values);
			
			if (orderId > 0) {
				List<Cart> cartItems = getCartByUser(userId);
				int total = 0;
				

				try {
					db.execSQL("CREATE TABLE IF NOT EXISTS order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, product_id INTEGER, count INTEGER, FOREIGN KEY(order_id) REFERENCES orders(id), FOREIGN KEY(product_id) REFERENCES products(id))");
				} catch (Exception e) {

				}
				

				for (Cart cart : cartItems) {
					ContentValues itemValues = new ContentValues();
					itemValues.put("order_id", orderId);
					itemValues.put("product_id", cart.getProduct().getId());
					itemValues.put("count", cart.getCount());
					db.insert("order_items", null, itemValues);
					total += cart.getProduct().getPrice() * cart.getCount();
				}
				

				db.delete("cart", "user_id = ?", new String[]{userId});
				
				db.setTransactionSuccessful();
				return orderId;
			}
		} finally {
			db.endTransaction();
		}
		return -1;
	}

	public List<com.example.fashionstoreapp.Model.Order> getOrdersByUserId(String userId) {
		SQLiteDatabase db = getReadableDatabase();
		boolean hasStatusColumn = ensureOrderStatusColumn(db);
		
		String query = hasStatusColumn
			? "SELECT id, payment_method, fullname, phone, address, created_at, status FROM orders WHERE user_id = ? ORDER BY created_at DESC"
			: "SELECT id, payment_method, fullname, phone, address, created_at FROM orders WHERE user_id = ? ORDER BY created_at DESC";
		Cursor cursor = db.rawQuery(query, new String[]{userId});
		List<com.example.fashionstoreapp.Model.Order> orders = new ArrayList<>();
		try {
			while (cursor.moveToNext()) {
				int orderId = cursor.getInt(0);
				com.example.fashionstoreapp.Model.Order o = new com.example.fashionstoreapp.Model.Order(0,0,null,null,null,null,null,null,null,null,null,null,null);
				o.setId(orderId);
				o.setPayment_Method(cursor.getString(1));
				o.setFullname(cursor.getString(2));
				o.setPhone(cursor.getString(3));
				o.setAddress(cursor.getString(4));
				

				if (!cursor.isNull(5)) {
					long createdAt = cursor.getLong(5);
					o.setBooking_Date(new java.sql.Date(createdAt));
				}

				if (hasStatusColumn && cursor.getColumnCount() > 6 && !cursor.isNull(6)) {
					o.setStatus(cursor.getString(6));
				} else {
					o.setStatus("Đang xử lý");
				}
				

				List<Order_Item> orderItems = new ArrayList<>();
				int total = 0;
				try {
					Cursor itemCursor = db.rawQuery("SELECT oi.id, oi.count, oi.product_id, p.name, p.description, p.price, p.quantity, p.sold, p.category_id, p.image FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?", new String[]{String.valueOf(orderId)});
					try {
						while (itemCursor.moveToNext()) {
							Order_Item item = new Order_Item(0, 0, null, o);
							item.setId(itemCursor.getInt(0));
							item.setCount(itemCursor.getInt(1));
							
							// Create Product
							Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
							product.setId(itemCursor.getInt(2));
							product.setProduct_Name(itemCursor.getString(3));
							product.setDescription(itemCursor.getString(4));
							product.setPrice(itemCursor.getInt(5));
							product.setQuantity(itemCursor.getInt(6));
							product.setSold(itemCursor.getInt(7));
							Category category = new Category(itemCursor.getInt(8), null, null, new ArrayList<>());
							product.setCategory(category);
							
							// Create ProductImage list from image field
							String imageUrl = itemCursor.getString(9);
							List<ProductImage> productImages = new ArrayList<>();
							if (imageUrl != null && !imageUrl.isEmpty()) {
								ProductImage productImage = new ProductImage(0, imageUrl, product);
								productImages.add(productImage);
							}
							product.setProductImage(productImages);
							
							item.setProduct(product);
							orderItems.add(item);
							total += product.getPrice() * item.getCount();
						}
					} finally {
						itemCursor.close();
					}
				} catch (Exception e) {

				}
				
				o.setOrder_Item(orderItems);
				o.setTotal(total);
				orders.add(o);
			}
		} finally {
			cursor.close();
		}
		return orders;
	}

	public List<com.example.fashionstoreapp.Model.Order> getOrdersByUserIdAndMethod(String userId, String method) {
		SQLiteDatabase db = getReadableDatabase();
		boolean hasStatusColumn = ensureOrderStatusColumn(db);
		
		String query = hasStatusColumn
			? "SELECT id, payment_method, fullname, phone, address, created_at, status FROM orders WHERE user_id = ? AND payment_method = ? ORDER BY created_at DESC"
			: "SELECT id, payment_method, fullname, phone, address, created_at FROM orders WHERE user_id = ? AND payment_method = ? ORDER BY created_at DESC";
		Cursor cursor = db.rawQuery(query, new String[]{userId, method});
		List<com.example.fashionstoreapp.Model.Order> orders = new ArrayList<>();
		try {
			while (cursor.moveToNext()) {
				int orderId = cursor.getInt(0);
				com.example.fashionstoreapp.Model.Order o = new com.example.fashionstoreapp.Model.Order(0,0,null,null,null,null,null,null,null,null,null,null,null);
				o.setId(orderId);
				o.setPayment_Method(cursor.getString(1));
				o.setFullname(cursor.getString(2));
				o.setPhone(cursor.getString(3));
				o.setAddress(cursor.getString(4));
				

				if (!cursor.isNull(5)) {
					long createdAt = cursor.getLong(5);
					o.setBooking_Date(new java.sql.Date(createdAt));
				}

				if (hasStatusColumn && cursor.getColumnCount() > 6 && !cursor.isNull(6)) {
					o.setStatus(cursor.getString(6));
				} else {
					o.setStatus("Đang xử lý");
				}
				
				// Load order items
				List<Order_Item> orderItems = new ArrayList<>();
				int total = 0;
				try {
					Cursor itemCursor = db.rawQuery("SELECT oi.id, oi.count, oi.product_id, p.name, p.description, p.price, p.quantity, p.sold, p.category_id, p.image FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?", new String[]{String.valueOf(orderId)});
					try {
						while (itemCursor.moveToNext()) {
							Order_Item item = new Order_Item(0, 0, null, o);
							item.setId(itemCursor.getInt(0));
							item.setCount(itemCursor.getInt(1));
							
							// Create Product
							Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
							product.setId(itemCursor.getInt(2));
							product.setProduct_Name(itemCursor.getString(3));
							product.setDescription(itemCursor.getString(4));
							product.setPrice(itemCursor.getInt(5));
							product.setQuantity(itemCursor.getInt(6));
							product.setSold(itemCursor.getInt(7));
							Category category = new Category(itemCursor.getInt(8), null, null, new ArrayList<>());
							product.setCategory(category);
							

							String imageUrl = itemCursor.getString(9);
							List<ProductImage> productImages = new ArrayList<>();
							if (imageUrl != null && !imageUrl.isEmpty()) {
								ProductImage productImage = new ProductImage(0, imageUrl, product);
								productImages.add(productImage);
							}
							product.setProductImage(productImages);
							
							item.setProduct(product);
							orderItems.add(item);
							total += product.getPrice() * item.getCount();
						}
					} finally {
						itemCursor.close();
					}
				} catch (Exception e) {

				}
				
				o.setOrder_Item(orderItems);
				o.setTotal(total);
				orders.add(o);
			}
		} finally {
			cursor.close();
		}
		return orders;
	}

	public boolean addToCart(String userId, int productId, int delta) {
		SQLiteDatabase db = getWritableDatabase();
		Cursor c = db.rawQuery("SELECT id, count FROM cart WHERE user_id = ? AND product_id = ?", new String[]{userId, String.valueOf(productId)});
		try {
			if (c.moveToFirst()) {
				int id = c.getInt(0);
				int current = c.getInt(1);
				int next = current + delta;
				if (next <= 0) {
					db.delete("cart", "id = ?", new String[]{String.valueOf(id)});
					return true;
				}
				ContentValues cv = new ContentValues();
				cv.put("count", next);
				return db.update("cart", cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
			} else if (delta > 0) {
				ContentValues cv = new ContentValues();
				cv.put("user_id", userId);
				cv.put("product_id", productId);
				cv.put("count", delta);
				return db.insert("cart", null, cv) > 0;
			} else {
				return false;
			}
		} finally {
			c.close();
		}
	}

	public boolean deleteCart(int cartId) {
		SQLiteDatabase db = getWritableDatabase();
		return db.delete("cart", "id = ?", new String[]{String.valueOf(cartId)}) > 0;
	}

	public boolean checkUsernameExists(String username) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE username = ?", new String[]{username});
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0) > 0;
			}
			return false;
		} finally {
			cursor.close();
		}
	}

	public boolean checkEmailExists(String email) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE email = ?", new String[]{email});
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0) > 0;
			}
			return false;
		} finally {
			cursor.close();
		}
	}

	public User createUser(String username, String fullname, String email, String password) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues u = new ContentValues();
		u.put("id", username);
		u.put("username", username);
		u.put("password", password);
		u.put("fullname", fullname);
		u.put("email", email);
		u.put("role", "user");
		long row = db.insert("users", null, u);
		if (row > 0) {
			User user = new User();
			user.setId(username);
			user.setUser_Name(fullname);
			user.setEmail(email);
			user.setRole("user");
			return user;
		}
		return null;
	}

	public boolean changePassword(String userId, String newPassword) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues cv = new ContentValues();
		cv.put("password", newPassword);
		return db.update("users", cv, "id = ?", new String[]{userId}) > 0;
	}

	public boolean updateUserProfile(String userId, String fullName, String email, String phone, String address, String avatar) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues cv = new ContentValues();
		cv.put("fullname", fullName);
		cv.put("email", email);
		cv.put("phone", phone);
		cv.put("address", address);
		if (avatar != null) cv.put("avatar", avatar);
		return db.update("users", cv, "id = ?", new String[]{userId}) > 0;
	}

	public User getUserById(String userId) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT id, username, fullname, email, avatar, phone, address, password FROM users WHERE id = ?", new String[]{userId});
		try {
			if (cursor.moveToFirst()) {
				User u = new User();
				u.setId(cursor.getString(0));
				u.setUser_Name(cursor.getString(2));
				u.setEmail(cursor.getString(3));
				u.setAvatar(cursor.getString(4));
				u.setPhone_Number(cursor.getString(5));
				u.setAddress(cursor.getString(6));
				u.setPassword(cursor.getString(7));
				return u;
			}
			return null;
		} finally {
			cursor.close();
		}
	}

	// ===== Generic CRUD helpers =====
	public long insert(String table, ContentValues values) {
		return getWritableDatabase().insert(table, null, values);
	}

	public int update(String table, ContentValues values, String whereClause, String[] whereArgs) {
		return getWritableDatabase().update(table, values, whereClause, whereArgs);
	}

	public int delete(String table, String whereClause, String[] whereArgs) {
		return getWritableDatabase().delete(table, whereClause, whereArgs);
	}

	public Cursor rawQuery(String sql, String[] args) {
		return getReadableDatabase().rawQuery(sql, args);
	}

	// ===== Admin CRUD Methods =====
	public List<Product> getAllProducts() {
		return queryProducts("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p ORDER BY p.created_at DESC");
	}

	public boolean addCategory(String name, String image) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("name", name);
		values.put("image", image != null ? image : "");
		return db.insert("categories", null, values) > 0;
	}

	public boolean updateCategory(int id, String name, String image) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("name", name);
		if (image != null) values.put("image", image);
		return db.update("categories", values, "id = ?", new String[]{String.valueOf(id)}) > 0;
	}

	public boolean addProduct(String name, String description, int price, int quantity, int categoryId, String image) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("name", name);
		values.put("description", description);
		values.put("price", price);
		values.put("quantity", quantity);
		values.put("category_id", categoryId);
		values.put("image", image != null ? image : "");
		values.put("sold", 0);
		values.put("is_active", 1);
		values.put("is_selling", 1);
		values.put("created_at", System.currentTimeMillis());
		return db.insert("products", null, values) > 0;
	}

	public boolean updateProduct(int id, String name, String description, int price, int quantity, int categoryId, String image) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("name", name);
		values.put("description", description);
		values.put("price", price);
		values.put("quantity", quantity);
		values.put("category_id", categoryId);
		if (image != null) values.put("image", image);
		return db.update("products", values, "id = ?", new String[]{String.valueOf(id)}) > 0;
	}

	public Product getProductById(int id) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT p.id, p.name, p.description, p.sold, p.is_active, p.is_selling, p.created_at, p.price, p.quantity, p.category_id, p.image FROM products p WHERE p.id = ?", new String[]{String.valueOf(id)});
		try {
			if (cursor.moveToFirst()) {
				Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
				product.setId(cursor.getInt(0));
				product.setProduct_Name(cursor.getString(1));
				product.setDescription(cursor.getString(2));
				product.setSold(cursor.getInt(3));
				product.setIs_Active(cursor.getInt(4));
				product.setIs_Selling(cursor.getInt(5));
				product.setPrice(cursor.getInt(7));
				product.setQuantity(cursor.getInt(8));
				Category category = new Category(cursor.getInt(9), null, null, new ArrayList<>());
				product.setCategory(category);
				
				// Create ProductImage list from image field
                String imageUrl = cursor.getString(10); // image field
				List<ProductImage> productImages = new ArrayList<>();
				if (imageUrl != null && !imageUrl.isEmpty()) {
                    ProductImage productImage = new ProductImage(0, imageUrl, product);
					productImages.add(productImage);
				}
				product.setProductImage(productImages);
				
				return product;
			}
			return null;
		} finally {
			cursor.close();
		}
	}

	public Category getCategoryById(int id) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT id, name, image FROM categories WHERE id = ?", new String[]{String.valueOf(id)});
		try {
			if (cursor.moveToFirst()) {
				return new Category(
						cursor.getInt(0),
						cursor.getString(1),
						cursor.getString(2),
						new ArrayList<>()
				);
			}
			return null;
		} finally {
			cursor.close();
		}
	}

	public List<User> getAllUsers() {
		List<User> users = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT id, username, fullname, email, avatar, phone, address, role FROM users", null);
		try {
			while (cursor.moveToNext()) {
				User user = new User();
				user.setId(cursor.getString(0));
				user.setUser_Name(cursor.getString(2));
				user.setEmail(cursor.getString(3));
				user.setAvatar(cursor.getString(4));
				user.setPhone_Number(cursor.getString(5));
				user.setAddress(cursor.getString(6));
				user.setRole(cursor.getString(7));
				users.add(user);
			}
		} finally {
			cursor.close();
		}
		return users;
	}

	public boolean addUser(String username, String fullname, String email, String phone, String address, String password, String role) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("id", username);
		values.put("username", username);
		values.put("fullname", fullname);
		values.put("email", email);
		values.put("phone", phone);
		values.put("address", address);
		values.put("password", password);
		values.put("role", role != null ? role : "user");
		return db.insert("users", null, values) > 0;
	}

	public boolean updateUser(String userId, String fullname, String email, String phone, String address, String password, String role) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("fullname", fullname);
		values.put("email", email);
		values.put("phone", phone);
		values.put("address", address);
		if (password != null && !password.isEmpty()) {
			values.put("password", password);
		}
		if (role != null) {
			values.put("role", role);
		}
		return db.update("users", values, "id = ?", new String[]{userId}) > 0;
	}

	public boolean updateUserWithAvatar(String userId, String fullname, String email, String phone, String address, String password, String role, String avatar) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("fullname", fullname);
		values.put("email", email);
		values.put("phone", phone);
		values.put("address", address);
		if (password != null && !password.isEmpty()) {
			values.put("password", password);
		}
		if (role != null) {
			values.put("role", role);
		}
		if (avatar != null && !avatar.isEmpty()) {
			values.put("avatar", avatar);
		}
		return db.update("users", values, "id = ?", new String[]{userId}) > 0;
	}

	// ===== Order Management Methods =====
	public List<Order> getAllOrders() {
		List<Order> orders = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		boolean hasStatusColumn = ensureOrderStatusColumn(db);
		
		String query = hasStatusColumn 
			? "SELECT id, payment_method, fullname, phone, address, created_at, user_id, status FROM orders ORDER BY created_at DESC"
			: "SELECT id, payment_method, fullname, phone, address, created_at, user_id FROM orders ORDER BY created_at DESC";
		Cursor cursor = db.rawQuery(query, null);
		try {
			while (cursor.moveToNext()) {
				int orderId = cursor.getInt(0);
				Order order = new Order(0,0,null,null,null,null,null,null,null,null,null,null,null);
				order.setId(orderId);
				order.setPayment_Method(cursor.getString(1));
				order.setFullname(cursor.getString(2));
				order.setPhone(cursor.getString(3));
				order.setAddress(cursor.getString(4));
				if (!cursor.isNull(5)) {
					order.setBooking_Date(new java.sql.Date(cursor.getLong(5)));
				}
				
				// Load user info
				String userId = cursor.getString(6);
				if (userId != null) {
					User user = getUserById(userId);
					order.setUser(user);
				}
				// Set status
				if (hasStatusColumn && cursor.getColumnCount() > 7 && !cursor.isNull(7)) {
					order.setStatus(cursor.getString(7));
				} else {
					order.setStatus("Đang xử lý");
				}
				
				// Load order items
				List<Order_Item> orderItems = new ArrayList<>();
				int total = 0;
				try {
					Cursor itemCursor = db.rawQuery("SELECT oi.id, oi.count, oi.product_id, p.name, p.description, p.price, p.quantity, p.sold, p.category_id, p.image FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?", new String[]{String.valueOf(orderId)});
					try {
						while (itemCursor.moveToNext()) {
							Order_Item item = new Order_Item(0, 0, null, order);
							item.setId(itemCursor.getInt(0));
							item.setCount(itemCursor.getInt(1));
							
							// Create Product
							Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
							product.setId(itemCursor.getInt(2));
							product.setProduct_Name(itemCursor.getString(3));
							product.setDescription(itemCursor.getString(4));
							product.setPrice(itemCursor.getInt(5));
							product.setQuantity(itemCursor.getInt(6));
							product.setSold(itemCursor.getInt(7));
							Category category = new Category(itemCursor.getInt(8), null, null, new ArrayList<>());
							product.setCategory(category);
							
							// Create ProductImage list from image field
							String imageUrl = itemCursor.getString(9);
							List<ProductImage> productImages = new ArrayList<>();
							if (imageUrl != null && !imageUrl.isEmpty()) {
								ProductImage productImage = new ProductImage(0, imageUrl, product);
								productImages.add(productImage);
							}
							product.setProductImage(productImages);
							
							item.setProduct(product);
							orderItems.add(item);
							total += product.getPrice() * item.getCount();
						}
					} finally {
						itemCursor.close();
					}
				} catch (Exception e) {
					// order_items table might not exist yet
				}
				
				order.setOrder_Item(orderItems);
				order.setTotal(total);
				orders.add(order);
			}
		} finally {
			cursor.close();
		}
		return orders;
	}

	public List<Order> getRecentOrders(int limit) {
		List<Order> orders = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		boolean hasStatusColumn = ensureOrderStatusColumn(db);
		String query = hasStatusColumn
				? "SELECT id, payment_method, fullname, phone, address, created_at, user_id, status FROM orders ORDER BY created_at DESC LIMIT ?"
				: "SELECT id, payment_method, fullname, phone, address, created_at, user_id FROM orders ORDER BY created_at DESC LIMIT ?";
		Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)});
		try {
			while (cursor.moveToNext()) {
				int orderId = cursor.getInt(0);
				Order order = new Order(0,0,null,null,null,null,null,null,null,null,null,null,null);
				order.setId(orderId);
				order.setPayment_Method(cursor.getString(1));
				order.setFullname(cursor.getString(2));
				order.setPhone(cursor.getString(3));
				order.setAddress(cursor.getString(4));
				if (!cursor.isNull(5)) {
					order.setBooking_Date(new java.sql.Date(cursor.getLong(5)));
				}
				
				// Load user info
				String userId = cursor.getString(6);
				if (userId != null) {
					User user = getUserById(userId);
					order.setUser(user);
				}
				if (hasStatusColumn && cursor.getColumnCount() > 7 && !cursor.isNull(7)) {
					order.setStatus(cursor.getString(7));
				} else {
					order.setStatus("Đang xử lý");
				}
				
				// Load order items
				List<Order_Item> orderItems = new ArrayList<>();
				int total = 0;
				try {
					Cursor itemCursor = db.rawQuery("SELECT oi.id, oi.count, oi.product_id, p.name, p.description, p.price, p.quantity, p.sold, p.category_id, p.image FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?", new String[]{String.valueOf(orderId)});
					try {
						while (itemCursor.moveToNext()) {
							Order_Item item = new Order_Item(0, 0, null, order);
							item.setId(itemCursor.getInt(0));
							item.setCount(itemCursor.getInt(1));
							
							// Create Product
							Product product = new Product(0, null, null, 0, 0, 0, null, 0, 0, null, null, null, null);
							product.setId(itemCursor.getInt(2));
							product.setProduct_Name(itemCursor.getString(3));
							product.setDescription(itemCursor.getString(4));
							product.setPrice(itemCursor.getInt(5));
							product.setQuantity(itemCursor.getInt(6));
							product.setSold(itemCursor.getInt(7));
							Category category = new Category(itemCursor.getInt(8), null, null, new ArrayList<>());
							product.setCategory(category);
							
							// Create ProductImage list from image field
							String imageUrl = itemCursor.getString(9);
							List<ProductImage> productImages = new ArrayList<>();
							if (imageUrl != null && !imageUrl.isEmpty()) {
								ProductImage productImage = new ProductImage(0, imageUrl, product);
								productImages.add(productImage);
							}
							product.setProductImage(productImages);
							
							item.setProduct(product);
							orderItems.add(item);
							total += product.getPrice() * item.getCount();
						}
					} finally {
						itemCursor.close();
					}
				} catch (Exception e) {
					// order_items table might not exist yet
				}
				
				order.setOrder_Item(orderItems);
				order.setTotal(total);
				orders.add(order);
			}
		} finally {
			cursor.close();
		}
		return orders;
	}

	public boolean updateOrder(int orderId, String fullname, String phone, String address, String paymentMethod) {
		SQLiteDatabase db = getWritableDatabase();
		ContentValues values = new ContentValues();
		values.put("fullname", fullname);
		values.put("phone", phone);
		values.put("address", address);
		values.put("payment_method", paymentMethod);
		return db.update("orders", values, "id = ?", new String[]{String.valueOf(orderId)}) > 0;
	}

	public boolean updateOrderStatus(int orderId, String status) {
		SQLiteDatabase db = getWritableDatabase();
		ensureOrderStatusColumn(db);
		ContentValues values = new ContentValues();
		values.put("status", status);
		return db.update("orders", values, "id = ?", new String[]{String.valueOf(orderId)}) > 0;
	}

	public boolean updateOrderWithStatus(int orderId, String fullname, String phone, String address, String paymentMethod, String status) {
		SQLiteDatabase db = getWritableDatabase();
		ensureOrderStatusColumn(db);
		ContentValues values = new ContentValues();
		values.put("fullname", fullname);
		values.put("phone", phone);
		values.put("address", address);
		values.put("payment_method", paymentMethod);
		values.put("status", status);
		return db.update("orders", values, "id = ?", new String[]{String.valueOf(orderId)}) > 0;
	}

	public boolean deleteOrder(int orderId) {
		SQLiteDatabase db = getWritableDatabase();
		db.beginTransaction();
		try {
			// Delete order items first (foreign key constraint)
			db.delete("order_items", "order_id = ?", new String[]{String.valueOf(orderId)});
			// Delete order
			int deleted = db.delete("orders", "id = ?", new String[]{String.valueOf(orderId)});
			db.setTransactionSuccessful();
			return deleted > 0;
		} finally {
			db.endTransaction();
		}
	}

	// ===== Statistics Methods =====
	public int getTotalRevenue() {
		// Calculate total revenue from order items
		SQLiteDatabase db = getReadableDatabase();
		try {
			Cursor cursor = db.rawQuery("SELECT SUM(p.price * oi.count) FROM order_items oi JOIN products p ON oi.product_id = p.id", null);
			try {
				if (cursor.moveToFirst() && !cursor.isNull(0)) {
					return cursor.getInt(0);
				}
				return 0;
			} finally {
				cursor.close();
			}
		} catch (Exception e) {
			// If order_items table doesn't exist, return 0
			return 0;
		}
	}

	public int getTotalOrders() {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM orders", null);
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0);
			}
			return 0;
		} finally {
			cursor.close();
		}
	}

	public int getUserOrderCount(String userId) {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM orders WHERE user_id = ?", new String[]{userId});
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0);
			}
			return 0;
		} finally {
			cursor.close();
		}
	}

	public int getUserTotalPaid(String userId) {
		SQLiteDatabase db = getReadableDatabase();
		try {
			Cursor cursor = db.rawQuery("SELECT SUM(p.price * oi.count) FROM order_items oi JOIN products p ON oi.product_id = p.id JOIN orders o ON oi.order_id = o.id WHERE o.user_id = ?", new String[]{userId});
			try {
				if (cursor.moveToFirst() && !cursor.isNull(0)) {
					return cursor.getInt(0);
				}
				return 0;
			} finally {
				cursor.close();
			}
		} catch (Exception e) {
			return 0;
		}
	}

	public int getTotalUsers() {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0);
			}
			return 0;
		} finally {
			cursor.close();
		}
	}

	public int getTotalProducts() {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM products", null);
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0);
			}
			return 0;
		} finally {
			cursor.close();
		}
	}

	public int getTotalCategories() {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM categories", null);
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0);
			}
			return 0;
		} finally {
			cursor.close();
		}
	}

	// Debug method to check if admin user exists
	public boolean checkAdminUserExists() {
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE username = ? AND password = ?", new String[]{"admin", "123456"});
		try {
			if (cursor.moveToFirst()) {
				return cursor.getInt(0) > 0;
			}
			return false;
		} finally {
			cursor.close();
		}
	}

	// Debug method to get all users
	public List<String> getAllUsernames() {
		List<String> usernames = new ArrayList<>();
		SQLiteDatabase db = getReadableDatabase();
		Cursor cursor = db.rawQuery("SELECT username FROM users", null);
		try {
			while (cursor.moveToNext()) {
				usernames.add(cursor.getString(0));
			}
		} finally {
			cursor.close();
		}
		return usernames;
	}
}
