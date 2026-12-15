
package com.evaluacion.fotografias;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class FotografiaDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fotografias.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "fotografias";

    public FotografiaDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE fotografias ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "descripcion TEXT NOT NULL, "
                + "ruta TEXT NOT NULL"
                + ")";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        // Aquí se implementarán las futuras migraciones.
    }

    public long guardarFotografia(String nombre,
                                  String descripcion,
                                  String ruta) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("ruta", ruta);

        return db.insertOrThrow(TABLE_NAME, null, valores);
    }


    public List<Fotografia> listarFotografias() {

        List<Fotografia> fotografias = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT id, nombre, descripcion, ruta "
                + "FROM fotografias ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {

            while (cursor.moveToNext()) {

                Fotografia fotografia = new Fotografia(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );

                fotografias.add(fotografia);
            }
        }

        return fotografias;
    }

    public static class Fotografia {

        public final long id;
        public final String nombre;
        public final String descripcion;
        public final String ruta;

        public Fotografia(long id, String nombre,
                          String descripcion, String ruta) {

            this.id = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.ruta = ruta;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

}
