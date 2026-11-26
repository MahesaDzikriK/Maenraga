package com.example.maenraga;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class RoleFilterBottomSheetFragment extends BottomSheetDialogFragment {

    public interface RoleFilterListener {
        void onRoleFilterApplied(List<String> selectedRoles);
    }

    private RoleFilterListener mListener;
    private ChipGroup chipGroupRoles;
    private List<String> previouslySelectedRoles = new ArrayList<>();

    public static RoleFilterBottomSheetFragment newInstance(ArrayList<String> activeFilters) {
        RoleFilterBottomSheetFragment fragment = new RoleFilterBottomSheetFragment();
        Bundle args = new Bundle();
        args.putStringArrayList("active_filters", activeFilters);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof RoleFilterListener) {
            mListener = (RoleFilterListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement RoleFilterListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_filter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        chipGroupRoles = view.findViewById(R.id.chipGroupRoles);
        TextView buttonResetFilter = view.findViewById(R.id.buttonResetFilter);
        Button buttonApplyFilter = view.findViewById(R.id.buttonApplyFilter);

        if (getArguments() != null) {
            previouslySelectedRoles = getArguments().getStringArrayList("active_filters");
            if (previouslySelectedRoles != null) {
                for (int i = 0; i < chipGroupRoles.getChildCount(); i++) {
                    View child = chipGroupRoles.getChildAt(i);
                    if (child instanceof Chip) {
                        Chip chip = (Chip) child;
                        if (previouslySelectedRoles.contains(chip.getText().toString())) {
                            chip.setChecked(true);
                        }
                    }
                }
            }
        }

        buttonApplyFilter.setOnClickListener(v -> {
            List<String> selectedRoles = new ArrayList<>();
            for (int id : chipGroupRoles.getCheckedChipIds()) {
                Chip chip = chipGroupRoles.findViewById(id);
                selectedRoles.add(chip.getText().toString());
            }
            mListener.onRoleFilterApplied(selectedRoles);
            dismiss();
        });

        buttonResetFilter.setOnClickListener(v -> {
            chipGroupRoles.clearCheck();
            mListener.onRoleFilterApplied(new ArrayList<>());
            dismiss();
        });
    }
}
