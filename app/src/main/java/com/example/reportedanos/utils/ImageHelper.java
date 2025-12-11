package com.example.reportedanos.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 📷 Helper class para manejo de imágenes de la cámara
 * Gestiona permisos, captura de fotos y almacenamiento
 */
public class ImageHelper {

    private static final String TAG = "ImageHelper";
    public static final int CAMERA_PERMISSION_REQUEST_CODE = 101;
    public static final int CAMERA_REQUEST_CODE = 102;

    private Context context;
    private String currentPhotoPath;

    /**
     * Constructor
     * @param context Contexto de la aplicación
     */
    public ImageHelper(Context context) {
        this.context = context;
    }

    /**
     * ✅ Verificar si los permisos de cámara están otorgados
     * @return true si los permisos están otorgados
     */
    public boolean hasCameraPermission() {
        return ActivityCompat.checkSelfPermission(context,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 📝 Solicitar permisos de cámara
     * @param activity Activity desde donde se solicita
     */
    public void requestCameraPermission(Activity activity) {
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST_CODE);
    }

    /**
     * 📷 Crear un archivo temporal para guardar la foto
     * @return File para la foto
     * @throws IOException Si hay error al crear el archivo
     */
    private File createImageFile() throws IOException {
        // Crear nombre único para la imagen
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "REPORTE_" + timeStamp + "_";

        // Directorio de almacenamiento
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        // Crear el archivo
        File image = File.createTempFile(
                imageFileName,  /* prefijo */
                ".jpg",         /* sufijo */
                storageDir      /* directorio */
        );

        // Guardar la ruta para uso posterior
        currentPhotoPath = image.getAbsolutePath();
        Log.d(TAG, "Archivo de imagen creado: " + currentPhotoPath);

        return image;
    }

    /**
     * 📸 Abrir la cámara para tomar una foto
     * @param activity Activity desde donde se abre la cámara
     * @return Intent con la solicitud de cámara
     */
    public Intent openCamera(Activity activity) {
        if (!hasCameraPermission()) {
            requestCameraPermission(activity);
            return null;
        }

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // Verificar que hay una aplicación de cámara disponible
        if (takePictureIntent.resolveActivity(activity.getPackageManager()) != null) {
            // Crear el archivo donde se guardará la foto
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException e) {
                Log.e(TAG, "Error al crear archivo de imagen", e);
                return null;
            }

            // Continuar solo si el archivo fue creado exitosamente
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(context,
                        context.getPackageName() + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                return takePictureIntent;
            }
        }

        return null;
    }

    /**
     * 📁 Obtener la ruta de la última foto tomada
     * @return Ruta de la foto
     */
    public String getCurrentPhotoPath() {
        return currentPhotoPath;
    }

    /**
     * 🗑️ Eliminar una foto del almacenamiento
     * @param photoPath Ruta de la foto a eliminar
     * @return true si se eliminó exitosamente
     */
    public static boolean deletePhoto(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return false;
        }

        File file = new File(photoPath);
        if (file.exists()) {
            boolean deleted = file.delete();
            Log.d(TAG, "Foto eliminada: " + deleted + " - " + photoPath);
            return deleted;
        }

        return false;
    }

    /**
     * 🖼️ Cargar bitmap desde una ruta de archivo
     * @param photoPath Ruta de la foto
     * @param reqWidth Ancho requerido
     * @param reqHeight Alto requerido
     * @return Bitmap redimensionado
     */
    public static Bitmap loadBitmapFromPath(String photoPath, int reqWidth, int reqHeight) {
        if (photoPath == null || photoPath.isEmpty()) {
            return null;
        }

        // Primero decodificar solo los bounds para obtener dimensiones
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(photoPath, options);

        // Calcular inSampleSize
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

        // Decodificar el bitmap con el inSampleSize calculado
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(photoPath, options);
    }

    /**
     * 📏 Calcular el factor de escala para redimensionar la imagen
     * @param options Opciones del bitmap
     * @param reqWidth Ancho requerido
     * @param reqHeight Alto requerido
     * @return Factor de escala
     */
    private static int calculateInSampleSize(BitmapFactory.Options options,
                                             int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    /**
     * 💾 Comprimir y guardar imagen
     * @param bitmap Bitmap a comprimir
     * @param quality Calidad de compresión (0-100)
     * @return Ruta del archivo guardado
     */
    public String compressAndSaveImage(Bitmap bitmap, int quality) {
        try {
            File imageFile = createImageFile();
            FileOutputStream out = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
            out.flush();
            out.close();

            Log.d(TAG, "Imagen comprimida y guardada: " + imageFile.getAbsolutePath());
            return imageFile.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Error al comprimir y guardar imagen", e);
            return null;
        }
    }

    /**
     * ✅ Verificar si existe un archivo de foto
     * @param photoPath Ruta de la foto
     * @return true si existe
     */
    public static boolean photoExists(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return false;
        }

        File file = new File(photoPath);
        return file.exists();
    }

    /**
     * 📊 Obtener tamaño de archivo en KB
     * @param photoPath Ruta de la foto
     * @return Tamaño en KB
     */
    public static long getFileSizeKB(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return 0;
        }

        File file = new File(photoPath);
        if (file.exists()) {
            return file.length() / 1024;
        }

        return 0;
    }
}