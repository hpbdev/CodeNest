package com.example.tfg_hija.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tfg_hija.R;
import com.example.tfg_hija.models.Friend;
import com.example.tfg_hija.utils.AvatarUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * ADAPTADOR MULTI-VIEW
 * Este adaptador maneja dos XML distintos en la misma lista:
 * 1. Amigos confirmados (item_friend.xml)
 * 2. Solicitudes pendientes (item_friend_request.xml)
 */
public class FriendsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<Friend> friends;
    private Context context;
    private OnFriendClickListener listener;

    // Interfaz para delegar los clics al Fragment (Desacoplamiento)
    public interface OnFriendClickListener {
        void onFriendClick(Friend friend);
        void onAcceptClick(Friend friend);
        void onRejectClick(Friend friend);
        void onRemoveClick(Friend friend);
    }

    public void setOnFriendClickListener(OnFriendClickListener listener) {
        this.listener = listener;
    }

    public FriendsAdapter(List<Friend> friends, Context context) {
        this.friends = (friends != null) ? friends : new ArrayList<>();
        this.context = context;
    }

    public void updateFriends(List<Friend> newFriends) {
        this.friends = newFriends;
        notifyDataSetChanged();
    }

    /**
     * CLAVE DEL MULTI-VIEW
     * Le dice a onCreateViewHolder qué tipo de celda debe crear según la posición.
     */
    @Override
    public int getItemViewType(int position) {
        return friends.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflamos un XML u otro dependiendo del tipo devuelto en getItemViewType
        if (viewType == Friend.TYPE_REQUEST) {
            View view = inflater.inflate(R.layout.item_friend_request, parent, false);
            return new RequestViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_friend, parent, false);
            return new FriendViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Friend friend = friends.get(position);

        // Obtenemos el avatar usando nuestra clase de utilidad
        int avatarRes = AvatarUtils.getAvatarResource(friend.getName());

        if (getItemViewType(position) == Friend.TYPE_REQUEST) {
            // Hacemos un "cast" seguro al ViewHolder de solicitudes
            RequestViewHolder rh = (RequestViewHolder) holder;
            rh.tvName.setText(friend.getName());
            rh.tvTitle.setText(friend.getTitle());
            if (rh.ivAvatar != null) rh.ivAvatar.setImageResource(avatarRes);

            rh.btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAcceptClick(friend);
            });
            rh.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onRejectClick(friend);
            });
        } else {
            // Hacemos un "cast" seguro al ViewHolder de amigos
            FriendViewHolder fh = (FriendViewHolder) holder;
            fh.tvName.setText(friend.getName());
            fh.tvTitle.setText(friend.getTitle());
            if (fh.ivAvatar != null) fh.ivAvatar.setImageResource(avatarRes);

            fh.btnRemove.setOnClickListener(v -> {
                if (listener != null) listener.onRemoveClick(friend);
            });
            fh.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onFriendClick(friend);
            });
        }
    }

    @Override
    public int getItemCount() {
        return friends != null ? friends.size() : 0;
    }

    // VIEWHOLDERS

    public static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTitle;
        ImageView btnRemove, ivAvatar;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.user_name);
            tvTitle = itemView.findViewById(R.id.user_title);
            btnRemove = itemView.findViewById(R.id.btn_remove);
            ivAvatar = itemView.findViewById(R.id.user_avatar);
        }
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTitle;
        ImageView btnAccept, btnReject, ivAvatar;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.user_name);
            tvTitle = itemView.findViewById(R.id.user_title);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnReject = itemView.findViewById(R.id.btn_reject);
            ivAvatar = itemView.findViewById(R.id.user_avatar);
        }
    }
}