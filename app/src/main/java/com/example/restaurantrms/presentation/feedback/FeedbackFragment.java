package com.example.restaurantrms.presentation.feedback;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.DateUtils;
import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.data.models.Feedback;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.databinding.FragmentSimpleListBinding;
import com.example.restaurantrms.presentation.main.SessionViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Feedback screen: Customers can submit ratings/reviews; Managers view all reviews.
 */
public class FeedbackFragment extends Fragment {

    private FragmentSimpleListBinding binding;
    private FeedbackViewModel viewModel;
    private SessionViewModel sessionViewModel;
    private FeedbackListAdapter adapter;
    private UserProfile currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSimpleListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(FeedbackViewModel.class);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        binding.listEmptyText.setText("No feedback submitted yet.");
        adapter = new FeedbackListAdapter();
        binding.listRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listRecyclerView.setAdapter(adapter);

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            currentUser = user;
            if (user.getUserRole().isManagement()) {
                binding.listFab.setVisibility(View.GONE);
                viewModel.startObserving();
            } else {
                binding.listFab.setVisibility(View.VISIBLE);
                binding.listFab.setText("Leave Feedback");
                binding.listFab.setOnClickListener(v -> showFeedbackDialog());
                binding.listEmptyText.setVisibility(View.VISIBLE);
                binding.listEmptyText.setText("Tap 'Leave Feedback' below to rate your dining experience.");
            }
        });

        viewModel.getFeedbacks().observe(getViewLifecycleOwner(), res -> {
            if (res.isLoading()) {
                binding.listProgress.setVisibility(View.VISIBLE);
            } else if (res.isSuccess()) {
                binding.listProgress.setVisibility(View.GONE);
                if (res.getData() != null) {
                    adapter.submitList(res.getData());
                    binding.listEmptyText.setVisibility(res.getData().isEmpty() ? View.VISIBLE : View.GONE);
                }
            } else if (res.isError()) {
                binding.listProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showFeedbackDialog() {
        if (currentUser == null) return;
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        RatingBar ratingBar = new RatingBar(requireContext());
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1f);
        ratingBar.setRating(5f);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        ratingBar.setLayoutParams(rlp);

        EditText commentInput = new EditText(requireContext());
        commentInput.setHint("Share your experience...");
        commentInput.setMinLines(3);

        layout.addView(ratingBar);
        layout.addView(commentInput);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Rate Your Experience")
                .setView(layout)
                .setPositiveButton("Submit", (d, w) -> {
                    String text = commentInput.getText().toString().trim();
                    if (!InputValidator.isNotBlank(text)) {
                        Toast.makeText(requireContext(), "Please enter a comment", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Feedback fb = new Feedback(
                            null, currentUser.getUid(), currentUser.getFullName(),
                            text, ratingBar.getRating(), System.currentTimeMillis()
                    );
                    viewModel.submitFeedback(fb).observe(getViewLifecycleOwner(), res -> {
                        if (res.isSuccess()) Toast.makeText(requireContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                        else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class FeedbackListAdapter extends ListAdapter<Feedback, FeedbackListAdapter.Holder> {
        FeedbackListAdapter() {
            super(new DiffUtil.ItemCallback<Feedback>() {
                @Override
                public boolean areItemsTheSame(@NonNull Feedback o, @NonNull Feedback n) {
                    return o.getFeedbackId() != null && o.getFeedbackId().equals(n.getFeedbackId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Feedback o, @NonNull Feedback n) {
                    return o.equals(n);
                }
            });
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = new MaterialCardView(parent.getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.bottomMargin = (int) (10 * parent.getResources().getDisplayMetrics().density);
            card.setLayoutParams(lp);
            card.setStrokeColor(ContextCompat.getColor(parent.getContext(), R.color.divider));
            card.setStrokeWidth((int) parent.getResources().getDisplayMetrics().density);
            card.setRadius(12 * parent.getResources().getDisplayMetrics().density);
            card.setCardBackgroundColor(ContextCompat.getColor(parent.getContext(), R.color.surface));

            LinearLayout inner = new LinearLayout(parent.getContext());
            inner.setOrientation(LinearLayout.VERTICAL);
            int p = (int) (14 * parent.getResources().getDisplayMetrics().density);
            inner.setPadding(p, p, p, p);

            TextView header = new TextView(parent.getContext());
            header.setTextSize(14f);
            header.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textPrimary));

            TextView rating = new TextView(parent.getContext());
            rating.setTextSize(12f);
            rating.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.accent));

            TextView body = new TextView(parent.getContext());
            body.setTextSize(14f);
            body.setPadding(0, 8, 0, 0);
            body.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textSecondary));

            inner.addView(header);
            inner.addView(rating);
            inner.addView(body);
            card.addView(inner);
            return new Holder(card, header, rating, body);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Feedback fb = getItem(position);
            h.header.setText(fb.getCustomerName() + " • " + DateUtils.formatTimestamp(fb.getTimestamp()));
            h.rating.setText(String.format("Rating: %.1f / 5.0", fb.getRating()));
            h.body.setText(fb.getFeedback());
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView header, rating, body;

            Holder(View root, TextView header, TextView rating, TextView body) {
                super(root);
                this.header = header;
                this.rating = rating;
                this.body = body;
            }
        }
    }
}
