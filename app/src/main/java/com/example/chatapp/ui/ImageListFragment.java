package com.example.chatapp.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatapp.R;
import com.example.chatapp.adapters.ImageListRecyclerAdapter;
import com.example.chatapp.util.Avatars;

import java.util.Arrays;
import java.util.List;

public class ImageListFragment extends Fragment implements ImageListRecyclerAdapter.ImageListRecyclerClickListener {

    private static final int NUM_COLUMNS = 3;

    private final List<String> mImages = Arrays.asList(Avatars.NAMES);
    private IProfile mIProfile;

    public static ImageListFragment newInstance() {
        return new ImageListFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_image_list, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.image_list_recyclerview);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), NUM_COLUMNS));
        recyclerView.setAdapter(new ImageListRecyclerAdapter(requireContext(), mImages, this));
        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mIProfile = (IProfile) context;
    }

    @Override
    public void onImageSelected(int position) {
        mIProfile.onImageSelected(mImages.get(position));
    }
}
