package com.example.restaurantrms.presentation.reservations;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.example.restaurantrms.core.constants.ReservationStatus;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.Reservation;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.databinding.FragmentSimpleListBinding;
import com.example.restaurantrms.presentation.common.StatusBadgeHelper;
import com.example.restaurantrms.presentation.main.SessionViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Calendar;

/**
 * Reservations screen supporting Customer booking/cancellation, Waiter viewing, and Manager confirmation.
 */
public class ReservationsFragment extends Fragment {

    private FragmentSimpleListBinding binding;
    private ReservationsViewModel viewModel;
    private SessionViewModel sessionViewModel;
    private ReservationAdapter adapter;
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
        viewModel = new ViewModelProvider(this).get(ReservationsViewModel.class);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        binding.listEmptyText.setText("No reservations found.");
        binding.listRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            currentUser = user;
            if (adapter == null) {
                adapter = new ReservationAdapter();
                binding.listRecyclerView.setAdapter(adapter);
            }
            if (user.getUserRole() == UserRole.CUSTOMER) {
                binding.listFab.setVisibility(View.VISIBLE);
                binding.listFab.setText("Book Table");
                binding.listFab.setOnClickListener(v -> showCreateBookingDialog());
                viewModel.startObserving(user.getUid());
            } else {
                binding.listFab.setVisibility(View.GONE);
                viewModel.startObserving(null);
            }
        });

        viewModel.getReservations().observe(getViewLifecycleOwner(), res -> {
            if (res.isLoading()) {
                binding.listProgress.setVisibility(View.VISIBLE);
            } else if (res.isSuccess()) {
                binding.listProgress.setVisibility(View.GONE);
                if (adapter != null && res.getData() != null) {
                    adapter.submitList(res.getData());
                    binding.listEmptyText.setVisibility(res.getData().isEmpty() ? View.VISIBLE : View.GONE);
                }
            } else if (res.isError()) {
                binding.listProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showCreateBookingDialog() {
        if (currentUser == null) return;
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText guestsInput = new EditText(requireContext());
        guestsInput.setHint("Number of guests (e.g. 4)");
        guestsInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        Calendar selected = Calendar.getInstance();
        final String[] dateStr = {""};
        final String[] timeStr = {""};

        MaterialButton dateBtn = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        dateBtn.setText("Select Date");
        MaterialButton timeBtn = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        timeBtn.setText("Select Time");

        dateBtn.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
                selected.set(y, m, d);
                dateStr[0] = DateUtils.formatDateForReservation(y, m, d);
                dateBtn.setText("Date: " + dateStr[0]);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000L);
            dp.show();
        });

        timeBtn.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new TimePickerDialog(requireContext(), (view, h, min) -> {
                selected.set(Calendar.HOUR_OF_DAY, h);
                selected.set(Calendar.MINUTE, min);
                timeStr[0] = DateUtils.formatTimeForReservation(h, min);
                timeBtn.setText("Time: " + timeStr[0]);
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
        });

        layout.addView(guestsInput);
        layout.addView(dateBtn);
        layout.addView(timeBtn);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Book a Table")
                .setView(layout)
                .setPositiveButton("Submit", (d, w) -> {
                    Integer guests = InputValidator.parsePositiveInt(guestsInput.getText().toString());
                    if (guests == null || dateStr[0].isEmpty() || timeStr[0].isEmpty()) {
                        Toast.makeText(requireContext(), "Enter guests, date, and time", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!DateUtils.isFutureOrNow(selected.getTimeInMillis())) {
                        Toast.makeText(requireContext(), "Please select a future date and time", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Reservation reservation = new Reservation(
                            null, currentUser.getUid(), currentUser.getFullName(),
                            dateStr[0], timeStr[0], guests, ReservationStatus.PENDING.getKey(),
                            "", "", System.currentTimeMillis()
                    );
                    viewModel.createReservation(reservation).observe(getViewLifecycleOwner(), res -> {
                        if (res.isSuccess()) Toast.makeText(requireContext(), "Reservation submitted", Toast.LENGTH_SHORT).show();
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

    private class ReservationAdapter extends ListAdapter<Reservation, ReservationAdapter.Holder> {
        ReservationAdapter() {
            super(new DiffUtil.ItemCallback<Reservation>() {
                @Override
                public boolean areItemsTheSame(@NonNull Reservation o, @NonNull Reservation n) {
                    return o.getReservationId() != null && o.getReservationId().equals(n.getReservationId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Reservation o, @NonNull Reservation n) {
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

            LinearLayout top = new LinearLayout(parent.getContext());
            top.setOrientation(LinearLayout.HORIZONTAL);
            TextView title = new TextView(parent.getContext());
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            title.setTextSize(15f);
            title.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textPrimary));

            TextView badge = new TextView(parent.getContext());
            badge.setPadding(20, 8, 20, 8);
            badge.setTextSize(11f);
            top.addView(title);
            top.addView(badge);

            TextView details = new TextView(parent.getContext());
            details.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textSecondary));
            details.setTextSize(13f);

            LinearLayout actions = new LinearLayout(parent.getContext());
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, 10, 0, 0);
            MaterialButton confirmBtn = new MaterialButton(parent.getContext());
            confirmBtn.setText("Confirm");
            MaterialButton cancelBtn = new MaterialButton(parent.getContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            cancelBtn.setText("Cancel");
            actions.addView(confirmBtn);
            actions.addView(cancelBtn);

            inner.addView(top);
            inner.addView(details);
            inner.addView(actions);
            card.addView(inner);
            return new Holder(card, title, badge, details, confirmBtn, cancelBtn);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Reservation r = getItem(position);
            ReservationStatus status = r.getReservationStatus();
            String guestTitle = r.getCustomerName().isEmpty()
                    ? r.getNumberOfGuests() + " Guests"
                    : r.getCustomerName() + " (" + r.getNumberOfGuests() + " guests)";
            h.title.setText(guestTitle);
            StatusBadgeHelper.applyReservationStatus(h.badge, status);

            String tableText = r.getTableNumber().isEmpty() ? "" : " • Table " + r.getTableNumber();
            h.details.setText(r.getReservationDate() + " at " + r.getReservationTime() + tableText);

            h.confirmBtn.setVisibility(View.GONE);
            h.cancelBtn.setVisibility(View.GONE);

            boolean isPending = status == ReservationStatus.PENDING;
            if (isPending && currentUser != null) {
                if (currentUser.getUserRole().isManagement()) {
                    h.confirmBtn.setVisibility(View.VISIBLE);
                    h.cancelBtn.setVisibility(View.VISIBLE);
                    h.confirmBtn.setOnClickListener(v -> showConfirmDialog(r));
                    h.cancelBtn.setOnClickListener(v -> {
                        if (r.getReservationId() != null) {
                            viewModel.updateStatus(r.getReservationId(), ReservationStatus.CANCELLED, null);
                        }
                    });
                } else if (currentUser.getUserRole() == UserRole.CUSTOMER) {
                    h.cancelBtn.setVisibility(View.VISIBLE);
                    h.cancelBtn.setOnClickListener(v -> {
                        if (r.getReservationId() != null) {
                            viewModel.updateStatus(r.getReservationId(), ReservationStatus.CANCELLED, null);
                        }
                    });
                }
            }
        }

        private void showConfirmDialog(@NonNull Reservation r) {
            EditText tableInput = new EditText(requireContext());
            tableInput.setHint("Assign table number (optional)");
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Confirm Reservation")
                    .setView(tableInput)
                    .setPositiveButton("Confirm", (d, w) -> {
                        if (r.getReservationId() != null) {
                            viewModel.updateStatus(
                                    r.getReservationId(),
                                    ReservationStatus.CONFIRMED,
                                    tableInput.getText().toString()
                            );
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView title, badge, details;
            final MaterialButton confirmBtn, cancelBtn;

            Holder(View root, TextView title, TextView badge, TextView details, MaterialButton confirmBtn, MaterialButton cancelBtn) {
                super(root);
                this.title = title;
                this.badge = badge;
                this.details = details;
                this.confirmBtn = confirmBtn;
                this.cancelBtn = cancelBtn;
            }
        }
    }
}
