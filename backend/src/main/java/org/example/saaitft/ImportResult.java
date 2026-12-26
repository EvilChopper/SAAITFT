package org.example.saaitft;

/** How many match IDs Riot returned, and how many of those were new to our database. */
public record ImportResult(int found, int imported) {}
