package com.example.tennisscoreapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.Match;
import com.example.tennisscoreapp.models.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentMatchesAdapter extends RecyclerView.Adapter<RecentMatchesAdapter.RecentViewHolder> {

    private final List<Match> matchList;
    private final DatabaseHelper dbHelper;
    private final SimpleDateFormat sdf;

    public RecentMatchesAdapter(Context context, List<Match> matchList) {
        this.matchList = matchList;
        this.dbHelper = new DatabaseHelper(context);
        this.sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    @NonNull
    @Override
    public RecentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_match, parent, false);
        return new RecentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecentViewHolder holder, int position) {
        Match match = matchList.get(position);

        holder.tvDate.setText(sdf.format(new Date(match.getDateMillis())));
        
        String typeStr = match.getMatchType() + " - Best of " + match.getBestOfSets();
        holder.tvType.setText(typeStr);

        List<Player> t1Players = dbHelper.getPlayersForMatchTeam(match.getId(), 1);
        List<Player> t2Players = dbHelper.getPlayersForMatchTeam(match.getId(), 2);
        
        String t1Name = getTeamName(t1Players);
        String t2Name = getTeamName(t2Players);

        holder.tvMatchup.setText(t1Name + " vs " + t2Name);

        if (match.getWinnerTeam() == 1) {
            holder.tvWinner.setText("Winner: " + t1Name);
        } else if (match.getWinnerTeam() == 2) {
            holder.tvWinner.setText("Winner: " + t2Name);
        } else {
            holder.tvWinner.setText("In Progress");
        }

        holder.tvScore.setText(match.getScoreSummary());
        
        // Open the full scorecard when the item is clicked
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MatchSummaryActivity.class);
            intent.putExtra("MATCH_ID", match.getId());
            v.getContext().startActivity(intent);
        });
    }

    private String getTeamName(List<Player> players) {
        if (players.isEmpty()) return "Unknown";
        if (players.size() == 2) return players.get(0).getName() + " & " + players.get(1).getName();
        return players.get(0).getName();
    }

    @Override
    public int getItemCount() {
        return matchList.size();
    }

    static class RecentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvType, tvMatchup, tvWinner, tvScore;

        public RecentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvRecentDate);
            tvType = itemView.findViewById(R.id.tvRecentType);
            tvMatchup = itemView.findViewById(R.id.tvRecentMatchup);
            tvWinner = itemView.findViewById(R.id.tvRecentWinner);
            tvScore = itemView.findViewById(R.id.tvRecentScore);
        }
    }
}
