package com.example.apptreinos;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    private static final String COLLECTION_TREINOS = "treinos";
    private FirebaseFirestore db;

    public interface OnTreinosLoadedListener {
        void onTreinosLoaded(List<Treino> treinos);
        void onError(String error);
    }

    public interface OnOperationListener {
        void onSuccess(String message);
        void onError(String error);
    }

    public FirebaseHelper() {
        this.db = FirebaseFirestore.getInstance();
    }

    public void salvarTreino(Treino treino, OnOperationListener listener) {
        db.collection(COLLECTION_TREINOS)
                .add(treino)
                .addOnSuccessListener(documentReference -> {
                    treino.setId(documentReference.getId());
                    Log.d(TAG, "Treino salvo com sucesso: " + documentReference.getId());
                    if (listener != null) {
                        listener.onSuccess("Treino salvo com sucesso!");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao salvar treino", e);
                    if (listener != null) {
                        listener.onError("Erro ao salvar treino: " + e.getMessage());
                    }
                });
    }

    public void atualizarTreino(Treino treino, OnOperationListener listener) {
        if (treino.getId() == null || treino.getId().isEmpty()) {
            if (listener != null) {
                listener.onError("ID do treino não definido");
            }
            return;
        }

        db.collection(COLLECTION_TREINOS)
                .document(treino.getId())
                .set(treino)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Treino atualizado com sucesso: " + treino.getId());
                    if (listener != null) {
                        listener.onSuccess("Treino atualizado com sucesso!");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao atualizar treino", e);
                    if (listener != null) {
                        listener.onError("Erro ao atualizar treino: " + e.getMessage());
                    }
                });
    }

    public void deletarTreino(String treinoId, OnOperationListener listener) {
        if (treinoId == null || treinoId.isEmpty()) {
            if (listener != null) {
                listener.onError("ID do treino não definido");
            }
            return;
        }

        db.collection(COLLECTION_TREINOS)
                .document(treinoId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Treino deletado com sucesso: " + treinoId);
                    if (listener != null) {
                        listener.onSuccess("Treino deletado com sucesso!");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao deletar treino", e);
                    if (listener != null) {
                        listener.onError("Erro ao deletar treino: " + e.getMessage());
                    }
                });
    }

    public void carregarTodosTreinos(OnTreinosLoadedListener listener) {
        db.collection(COLLECTION_TREINOS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Treino> treinos = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Treino treino = doc.toObject(Treino.class);
                        treino.setId(doc.getId());
                        treinos.add(treino);
                    }
                    Log.d(TAG, "Treinos carregados: " + treinos.size());
                    if (listener != null) {
                        listener.onTreinosLoaded(treinos);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao carregar treinos", e);
                    if (listener != null) {
                        listener.onError("Erro ao carregar treinos: " + e.getMessage());
                    }
                });
    }

    public void carregarTreinosPorTipo(String tipoAtividade, OnTreinosLoadedListener listener) {
        db.collection(COLLECTION_TREINOS)
                .whereEqualTo("tipoAtividade", tipoAtividade)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Treino> treinos = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Treino treino = doc.toObject(Treino.class);
                        treino.setId(doc.getId());
                        treinos.add(treino);
                    }
                    Log.d(TAG, "Treinos por tipo carregados: " + treinos.size());
                    if (listener != null) {
                        listener.onTreinosLoaded(treinos);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao carregar treinos por tipo", e);
                    if (listener != null) {
                        listener.onError("Erro ao carregar treinos: " + e.getMessage());
                    }
                });
    }

    public void carregarTreinosConcluidos(OnTreinosLoadedListener listener) {
        db.collection(COLLECTION_TREINOS)
                .whereEqualTo("concluido", true)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Treino> treinos = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Treino treino = doc.toObject(Treino.class);
                        treino.setId(doc.getId());
                        treinos.add(treino);
                    }
                    Log.d(TAG, "Treinos concluídos carregados: " + treinos.size());
                    if (listener != null) {
                        listener.onTreinosLoaded(treinos);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erro ao carregar treinos concluídos", e);
                    if (listener != null) {
                        listener.onError("Erro ao carregar treinos: " + e.getMessage());
                    }
                });
    }
}
