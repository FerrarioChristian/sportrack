package it.unimib.icasiduso.sportrack.model.food;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

@Entity
public class Food implements Parcelable {
    @PrimaryKey
    private long id;
    private String label;
    private double calories;
    private double protein;
    private double fat;
    private double carbs;
    private String image;

    public Food() {
    }

    @Ignore
    public Food(long id, String label, double calories, double protein, double fat, double carbs, String image) {
        this.id = id;
        this.label = label;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
        this.image = image;
    }

    @Ignore
    public Food(String label, double calories, double protein, double fat, double carbs, String image) {
        this.label = label;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
        this.image = image;
        this.id = generateFoodId(label);
    }

    protected Food(Parcel in) {
        id = in.readLong();
        label = in.readString();
        calories = in.readDouble();
        protein = in.readDouble();
        fat = in.readDouble();
        carbs = in.readDouble();
        image = in.readString();
    }

    public static final Creator<Food> CREATOR = new Creator<Food>() {
        @Override
        public Food createFromParcel(Parcel in) {
            return new Food(in);
        }

        @Override
        public Food[] newArray(int size) {
            return new Food[size];
        }
    };

    private long generateFoodId(String name) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(name.getBytes());
            BigInteger no = new BigInteger(1, messageDigest);
            return Math.abs(no.longValue());
        } catch (NoSuchAlgorithmException e) {
            return 0;
        }
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public double getFat() {
        return fat;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }

    public double getCarbs() {
        return carbs;
    }

    public void setCarbs(double carbs) {
        this.carbs = carbs;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Food food = (Food) o;
        return id == food.id && Double.compare(food.calories, calories) == 0 && Double.compare(food.protein, protein) == 0 && Double.compare(food.fat, fat) == 0 && Double.compare(food.carbs, carbs) == 0 && Objects.equals(label, food.label) && Objects.equals(image, food.image);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, calories, protein, fat, carbs, image);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(label);
        dest.writeDouble(calories);
        dest.writeDouble(protein);
        dest.writeDouble(fat);
        dest.writeDouble(carbs);
        dest.writeString(image);
    }
}
