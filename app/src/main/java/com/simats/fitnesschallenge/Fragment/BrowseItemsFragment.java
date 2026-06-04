package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
// TODO: Create and import BrowseItemsAdapter and BrowseItem model


public class BrowseItemsFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_browse_items, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.rv_browse_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // TODO: Create mock data and set up the adapter
        return view;
    }
}