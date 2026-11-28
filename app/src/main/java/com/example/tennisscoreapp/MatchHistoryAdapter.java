package com.example.tennisscoreapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MatchHistoryAdapter extends RecyclerView.Adapter<MatchHistoryAdapter.MatchViewHolder> {

    private final List<Match> matchList;
    private final int myPlayerId;
    private final DatabaseHelper dbHelper;
    private final SimpleDateFormat sdf;

    public MatchHistoryAdapter(Context context, List<Match> matchList, int myPlayerId) {
        this.matchList = matchList;
        this.myPlayerId = myPlayerId;
        this.dbHelper = new DatabaseHelper(context);
        this.sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match_history, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matchList.get(position);
        
        holder.tvDate.setText(sdf.format(new Date(match.getDateMillis())));
        
        String typeString = match.getMatchType() + " - Best of " + match.getBestOfSets();
        holder.tvMatchType.setText(typeString);
        
        holder.tvScore.setText(match.getScoreSummary());

        int myTeam = dbHelper.getPlayerTeamInMatch(match.getId(), myPlayerId);
        int opponentTeam = (myTeam == 1) ? 2 : 1;
        
        List<Player> opponents = dbHelper.getPlayersForMatchTeam(match.getId(), opponentTeam);
        
        String oppName = "Unknown";
        if (opponents.size() == 2) {
            oppName = opponents.get(0).getName() + " & " + opponents.get(1).getName();
        } else if (opponents.size() == 1) {
            oppName = opponents.get(0).getName();
        }
        
        holder.tvOpponent.setText("vs " + oppName);

        if (match.getWinnerTeam() == myTeam) {
            holder.tvResult.setText("WON");
            holder.tvResult.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_tennis_lime));
        } else {
            holder.tvResult.setText("LOST");
            holder.tvResult.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.error_red));
        }
        
        // Open the full scorecard when the item is clicked
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MatchSummaryActivity.class);
            intent.putExtra("MATCH_ID", match.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return matchList.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvMatchType, tvOpponent, tvResult, tvScore;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvMatchType = itemView.findViewById(R.id.tvHistoryMatchType);
            tvOpponent = itemView.findViewById(R.id.tvHistoryOpponent);
            tvResult = itemView.findViewById(R.id.tvHistoryResult);
            tvScore = itemView.findViewById(R.id.tvHistoryScore);
        }
    }
}
