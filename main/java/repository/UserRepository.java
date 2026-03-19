package repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonObject;

import java.io.File;
import java.util.List;

import api.Resource;
import api.RetrofitClient;
import api.SupabaseAPI;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {

    private final SupabaseAPI supabaseAPI;

    public UserRepository() {
        // Asegúrate de que RetrofitClient.getClient() es estático y devuelve la instancia de Retrofit
        supabaseAPI = RetrofitClient.getInstance().create(SupabaseAPI.class);
    }
    public LiveData<Resource<JsonObject>> obtenerPerfil(String token, String userId) {
        MutableLiveData<Resource<JsonObject>> resultado = new MutableLiveData<>();
        resultado.setValue(Resource.loading(null));

        String filtroId = "eq." + userId;

        supabaseAPI.obtenerUsuario("Bearer " + token, filtroId, "*").enqueue(new Callback<List<JsonObject>>() {
            @Override
            public void onResponse(Call<List<JsonObject>> call, Response<List<JsonObject>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // Devolvemos el primer objeto de la lista que devuelve Supabase
                    resultado.setValue(Resource.success(response.body().get(0)));
                } else {
                    resultado.setValue(Resource.error("No se pudo cargar el perfil", null));
                }
            }

            @Override
            public void onFailure(Call<List<JsonObject>> call, Throwable t) {
                resultado.setValue(Resource.error(t.getMessage(), null));
            }
        });
        return resultado;
    }
    public LiveData<Resource<Void>> actualizarNombre(String token, String userId, String nuevoNombreUsuario) {
        MutableLiveData<Resource<Void>> resultado = new MutableLiveData<>();
        resultado.setValue(Resource.loading(null));

        JsonObject jsonUpdate = new JsonObject();
        // IMPORTANTE: Aquí usamos "usuario" porque es el nombre de la columna en tu tabla
        jsonUpdate.addProperty("usuario", nuevoNombreUsuario);

        String filtroId = "eq." + userId;

        supabaseAPI.actualizarUsuarioDB("Bearer " + token, filtroId, jsonUpdate).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    resultado.setValue(Resource.success(null));
                } else {
                    resultado.setValue(Resource.error("Error al actualizar el usuario en Supabase", null));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                resultado.setValue(Resource.error(t.getMessage(), null));
            }
        });
        return resultado;
    }

    public LiveData<Resource<Void>> subirFotoPerfil(String token, String userId, File archivoFoto) {
        MutableLiveData<Resource<Void>> resultado = new MutableLiveData<>();
        resultado.setValue(Resource.loading(null));

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), archivoFoto);
        MultipartBody.Part bodySubeImagen = MultipartBody.Part.createFormData("file", archivoFoto.getName(), requestFile);
        String nombreArchivo = userId + ".jpg";

        supabaseAPI.subirImagenPerfil("Bearer " + token, "avatares", nombreArchivo, bodySubeImagen).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    resultado.setValue(Resource.success(null));
                } else {
                    resultado.setValue(Resource.error("Error al subir foto al Storage", null));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                resultado.setValue(Resource.error(t.getMessage(), null));
            }
        });
        return resultado;
    }
}