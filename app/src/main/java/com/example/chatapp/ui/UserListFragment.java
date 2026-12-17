package com.example.chatapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatapp.R;
import com.example.chatapp.adapters.UserRecyclerAdapter;
import com.example.chatapp.models.User;

import java.util.ArrayList;

public class UserListFragment extends Fragment {

    private static final String ARG_USERS = "users";

    private ArrayList<User> mUserList = new ArrayList<>();

    public static UserListFragment newInstance(ArrayList<User> users) {
        UserListFragment fragment = new UserListFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(ARG_USERS, users);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            ArrayList<User> users = getArguments().getParcelableArrayList(ARG_USERS);
            if (users != null) mUserList = users;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_list, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.user_list_recycler_view);
        recyclerView.setAdapter(new UserRecyclerAdapter(mUserList));
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        return view;
    }
}
