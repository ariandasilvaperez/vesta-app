package com.vesta.app.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.vesta.app.data.entity.InvoiceProduct;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class InvoiceProductDao_Impl extends InvoiceProductDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InvoiceProduct> __insertionAdapterOfInvoiceProduct;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByInvoiceId;

  public InvoiceProductDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInvoiceProduct = new EntityInsertionAdapter<InvoiceProduct>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `invoice_products` (`id`,`invoiceId`,`name`,`quantity`,`unitPrice`,`sortOrder`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceProduct entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getInvoiceId());
        statement.bindString(3, entity.getName());
        statement.bindDouble(4, entity.getQuantity());
        statement.bindDouble(5, entity.getUnitPrice());
        statement.bindLong(6, entity.getSortOrder());
      }
    };
    this.__preparedStmtOfDeleteByInvoiceId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM invoice_products WHERE invoiceId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<InvoiceProduct> products,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfInvoiceProduct.insert(products);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object replaceForInvoice(final long invoiceId, final List<InvoiceProduct> products,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> InvoiceProductDao_Impl.super.replaceForInvoice(invoiceId, products, __cont), $completion);
  }

  @Override
  public Object deleteByInvoiceId(final long invoiceId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByInvoiceId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, invoiceId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteByInvoiceId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getByInvoiceId(final long invoiceId,
      final Continuation<? super List<InvoiceProduct>> $completion) {
    final String _sql = "SELECT * FROM invoice_products WHERE invoiceId = ? ORDER BY sortOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, invoiceId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<InvoiceProduct>>() {
      @Override
      @NonNull
      public List<InvoiceProduct> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final List<InvoiceProduct> _result = new ArrayList<InvoiceProduct>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceProduct _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpInvoiceId;
            _tmpInvoiceId = _cursor.getLong(_cursorIndexOfInvoiceId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            _item = new InvoiceProduct(_tmpId,_tmpInvoiceId,_tmpName,_tmpQuantity,_tmpUnitPrice,_tmpSortOrder);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
