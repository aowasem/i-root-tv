package com.iroot.tvstream;

import java.util.ArrayList;
import java.util.List;

final class MediaCatalog {
    static final String LIVE = "live";
    static final String MOVIE = "movie";
    static final String SERIES = "series";

    static final class Category {
        final String id;
        final String name;
        Category(String id, String name) { this.id = id; this.name = name; }
    }

    static final class Entry {
        final String kind, id, categoryId, name, icon, extension;
        Entry(String kind, String id, String categoryId, String name, String icon, String extension) {
            this.kind = kind; this.id = id; this.categoryId = categoryId;
            this.name = name; this.icon = icon; this.extension = extension;
        }
    }

    static final class Episode {
        final String id, name, extension, season, duration, icon;
        final int episodeNumber;
        Episode(String id, String name, String extension, String season, int episodeNumber, String duration, String icon) {
            this.id = id; this.name = name; this.extension = extension; this.season = season;
            this.episodeNumber = episodeNumber; this.duration = duration; this.icon = icon;
        }
    }

    static final class Details {
        String plot = "", genre = "", director = "", cast = "", releaseDate = "", rating = "", cover = "";
        final List<Episode> episodes = new ArrayList<>();
    }

    final List<Category> liveCategories = new ArrayList<>();
    final List<Category> movieCategories = new ArrayList<>();
    final List<Category> seriesCategories = new ArrayList<>();
    final List<Entry> live = new ArrayList<>();
    final List<Entry> movies = new ArrayList<>();
    final List<Entry> series = new ArrayList<>();
}
