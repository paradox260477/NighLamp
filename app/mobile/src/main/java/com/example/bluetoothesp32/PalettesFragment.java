package com.example.bluetoothesp32;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public final class PalettesFragment extends Fragment {
    private DataViewModel getDataViewModel() {
        return new ViewModelProvider(requireActivity()).get(DataViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ArrayList<String> list = new ArrayList<>();
        for (int palette : new Event.Lists().getIconsPalette()) {
            list.add(String.valueOf(palette));
        }
        View view = inflater.inflate(R.layout.fragment_palettes, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewPalette);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false));
        RecyclerViewAdapter adapter = new RecyclerViewAdapter();
        recyclerView.setAdapter(adapter);
        adapter.addItems("palette", null, list, getDataViewModel());
        return view;
    }
}
