package comp1110.ass1;

public class Location {
    private int x;
    private int y;
    static final int OUT = -1;

    /**
     * Given an x and y coordinate, construct the corresponding Location.
     *
     * Note that we can access the fields of the current location using the
     * `this` keyword.
     *
     * @param x The x coordinate
     * @param y The y coordinate
     */
    public Location(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Construct an off board Location.
     */
    public Location() {
        this.x = OUT;
        this.y = OUT;
    }

    /**
     * Given an integer from 0-15, construct the corresponding Location
     * defined as follows:
     *
     *            x
     *       0  1  2  3
     *   0   0  1  2  3
     * y 1   4  5  6  7
     *   2   8  9  10 11
     *   3   12 13 14 15
     *
     * Take a look at the previous constructors for Location to find how to set
     * the relevant fields (x and y coordinates) of this Location.
     *
     * @param position an integer from 0-15
     */
    public Location(int position){
        this.x = position % 4;
        this.y = (position - position % 4)/4;
    }

    /**
     * Given a two-character string representing a location on the board,
     * construct the corresponding Location.   Recall that the two characters
     * represent the x and y coordinates of the location, respectively, so
     * the string "03" corresponds to the location (0, 3).
     *
     * @param loc a String representing a Location on the board.
     */
    public Location(String loc) {
        assert (loc.length() == 2);
        char[] chars = loc.toCharArray();
        this.x = Integer.parseInt(String.valueOf(chars[0]));
        this.y = Integer.parseInt(String.valueOf(chars[1]));
    }

    /**
     * @return The x coordinate of this Location.
     */
    public int getX() {
        return this.x;
    }

    /**
     * @return The y coordinate of this Location.
     */
    public int getY() {
        return this.y;
    }

    /**
     * Set the x coordinate of this Location.
     * @param x The x coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Set the y coordinate of this Location.
     * @param y The y coordinate
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Return the position corresponding to this instance of Location on the
     * board (see the README.md for mapping specifications).
     *
     * @return The position corresponding to this Location
     */
    public int toPosition(){
        return this.y * 4 + this.x;
    }

    /**
     * Returns whether or not this location is on the WalkTheDog board or not
     * That is, whether or not both coordinates are between 0-3.
     *
     * Remember that you can access the x and y coordinates of this
     * instance of Location using the this keyword
     * (eg check out the getter and setter methods above).
     *
     * @return True if this location is off the board, False otherwise
     */
    public boolean offBoard() {
        return !(getX() >= 0 && getX() <= 3 && getY() >= 0 && getY() <= 3);
    }

    /**
     * Returns whether or not this location occupies the same location
     * as a given other location.  For this to be true, the x and y values
     * of this object would have to be the same as the x and y values of
     * the other object.
     *
     * @param other The location to compare to.
     * @return True if this location occupies the same location as the other
     * location, False otherwise
     */
    public boolean equals(Location other) {
        return this.x == other.x && this.y == other.y;
    }

    /**
     * Return the Manhattan distance between this location and a given other
     * locations.  See https://en.wikipedia.org/wiki/Taxicab_geometry for
     * the definition of Manhattan distance.
     *
     * @param other The location to calculate from.
     * @return the Manhattan distance between this and other
     */
    public int manhattanDistance(Location other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    // Returns the square of the distance between this location and another
    public int euclideanDistance(Location other) {
        return (int) Math.pow((this.x - other.x), 2) + (int) Math.pow((this.y - other.y), 2);
    }

    /**
     * Returns whether or not the current instance of location is adjacent to a
     * given other location.
     *
     * Note that adjacent implies either directly above, below or to the left or
     * right of this location, not diagonally.
     *
     * @param other The location to compare with
     * @return True if this location is adjacent to other, False otherwise
     */
    public boolean isAdjacent(Location other){
        return manhattanDistance(other) == 1;
    }

    /**
     * @return The string encoding of this Location.
     */
    @Override
    public String toString() {
        return this.x + "" + this.y;
    }

}