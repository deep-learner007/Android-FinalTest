package com.example.invictus_shubham.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.invictus_shubham.data.local.AppDatabase
import com.example.invictus_shubham.data.local.SecureSessionManager
import com.example.invictus_shubham.data.notification.BalanceNotifier
import com.example.invictus_shubham.data.notification.OrderStatusNotifier
import com.example.invictus_shubham.data.remote.ApiService
import com.example.invictus_shubham.data.repository.AuthRepository
import com.example.invictus_shubham.data.repository.BookRepository
import com.example.invictus_shubham.data.repository.ChatRepository
import com.example.invictus_shubham.data.repository.OrderRepository
import com.example.invictus_shubham.data.repository.WalletRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "book_market.db")
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SecureSessionManager {
        return SecureSessionManager(context)
    }

    @Provides
    @Singleton
    fun provideBalanceNotifier(@ApplicationContext context: Context): BalanceNotifier {
        return BalanceNotifier(context)
    }

    @Provides
    @Singleton
    fun provideOrderStatusNotifier(@ApplicationContext context: Context): OrderStatusNotifier {
        return OrderStatusNotifier(context)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(client: OkHttpClient): ApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(db: AppDatabase, sessionManager: SecureSessionManager): AuthRepository {
        return AuthRepository(db.userDao(), sessionManager)
    }

    @Provides
    @Singleton
    fun provideBookRepository(db: AppDatabase, apiService: ApiService): BookRepository {
        return BookRepository(db.bookDao(), apiService)
    }

    @Provides
    @Singleton
    fun provideChatRepository(db: AppDatabase): ChatRepository {
        return ChatRepository(db.messageDao(), db.chatSessionDao(), db.userDao())
    }

    @Provides
    @Singleton
    fun provideWalletRepository(db: AppDatabase, notifier: BalanceNotifier): WalletRepository {
        return WalletRepository(db.walletDao(), notifier)
    }

    @Provides
    @Singleton
    fun provideOrderRepository(
        db: AppDatabase,
        walletRepository: WalletRepository,
        orderStatusNotifier: OrderStatusNotifier
    ): OrderRepository {
        return OrderRepository(
            db.orderDao(),
            db.orderHistoryDao(),
            db.bookDao(),
            db.userDao(),
            walletRepository,
            orderStatusNotifier
        )
    }
}

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE orders ADD COLUMN bookTitle TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookAuthor TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookImageUrl TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookCondition TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookBranch TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookSemester TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN bookCourse TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN unitPriceCents INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE orders ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE orders ADD COLUMN totalPriceCents INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE orders ADD COLUMN paymentStatus TEXT NOT NULL DEFAULT 'PENDING'")
        db.execSQL("ALTER TABLE orders ADD COLUMN paymentMethod TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN lastError TEXT")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_buyerId ON orders(buyerId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_sellerId ON orders(sellerId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_status ON orders(status)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_updatedAt ON orders(updatedAt)")

        db.execSQL("CREATE TABLE IF NOT EXISTS order_history (id TEXT NOT NULL, orderId TEXT NOT NULL, fromStatus TEXT NOT NULL, toStatus TEXT NOT NULL, note TEXT, changedAt INTEGER NOT NULL, PRIMARY KEY(id))")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_order_history_orderId ON order_history(orderId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_order_history_changedAt ON order_history(changedAt)")

        db.execSQL("CREATE TABLE IF NOT EXISTS wallets (userId TEXT NOT NULL, balanceCents INTEGER NOT NULL, updatedAt INTEGER NOT NULL, PRIMARY KEY(userId))")
        db.execSQL("CREATE TABLE IF NOT EXISTS wallet_transactions (id TEXT NOT NULL, userId TEXT NOT NULL, orderId TEXT, type TEXT NOT NULL, amountCents INTEGER NOT NULL, balanceAfterCents INTEGER NOT NULL, createdAt INTEGER NOT NULL, reference TEXT, PRIMARY KEY(id))")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_userId ON wallet_transactions(userId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_createdAt ON wallet_transactions(createdAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_orderId ON wallet_transactions(orderId)")
    }
}
