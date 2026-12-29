package com.zerobounce;

import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * The model used for the GET /activity request.
 */
public class ZBActivityDataResponse {

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsFalse.class, nullSafe = false)
    private Boolean found = false;

    /** The API's own text: a day count, or a capped one such as "365+". */
    @SerializedName("active_in_days")
    @com.google.gson.annotations.JsonAdapter(StrictTypes.DayCount.class)
    @Nullable
    private String activeInDays = null;

    public @NotNull Boolean getFound() {
        return found;
    }

    public void setFound(@NotNull Boolean found) {
        this.found = found;
    }

    /**
     * The day count as a number; null when the API sent none. The API answers "365+" for more
     * than a year, which is 365 here: {@link #getActiveInDaysText()} tells the two apart.
     */
    public @Nullable Integer getActiveInDays() {
        return activeInDays == null ? null : StrictTypes.DayCount.days(activeInDays);
    }

    public void setActiveInDays(@Nullable Integer activeInDays) {
        this.activeInDays = activeInDays == null ? null : activeInDays.toString();
    }

    /** The day count as the API sent it, such as "180" or "365+"; null when it sent none. */
    public @Nullable String getActiveInDaysText() {
        return activeInDays;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ZBActivityDataResponse that = (ZBActivityDataResponse) o;
        return Objects.equals(found, that.found) && Objects.equals(activeInDays, that.activeInDays);
    }

    @Override
    public int hashCode() {
        return Objects.hash(found, activeInDays);
    }

    @Override
    public String toString() {
        return "ZBActivityDataResponse{" +
                "found=" + found +
                ", activeInDays='" + activeInDays + '\'' +
                '}';
    }
}
