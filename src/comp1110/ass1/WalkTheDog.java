package comp1110.ass1;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WalkTheDog {

    /** The location of the tree, initialised to off board */
    private Location tree = new Location();
    /** The location of the first cat, initialised to off board */
    private Location cat1 = new Location();
    /** The location of the second cat, initialised to off board */
    private Location cat2 = new Location();
    /**
     * An array storing the current game state of the board.
     * A position on the board can either be a Tree, Cat, Dog, Owner or Empty.
     * Consult the enum class State.Java for more information.
     * Note that the index of the array a state is stored in corresponds to the
     * position on the board (and therefore Location via the toPosition() method.
     *
     * The required dog and owner positions are not stored in this array,
     * rather than can be accessed via the requiredDogLocs and requiredOwnerLocs
     * arrays detailed below.
     */
    private final State[] board = new State[16];
    /**
     * An array of all required dog Locations on the board.
     * Note that this array may be empty if there are no required dog positions.
     */
    private Location[] requiredDogLocs;
    /**
     * An array of all required owner Locations on the board.
     * Note that this array may be empty if there are no required owner
     * positions.
     */
    private Location[] requiredOwnerLocs;
    /**
     * An array of all 4 dog pieces required to complete the challenge.
     * Check out the Piece.java class for more details.
     */
    private final Piece[] pieces = new Piece[]{new Piece(3), new Piece(2), new Piece(1), new Piece(0)};
    /**
     * The objective of the game.
     * Check out the Objective.java class for more details.
     */
    private final Objective objective;

    /**
     * Construct a new WalkTheDog game given an objective.
     */
    public WalkTheDog(Objective objective){
        this.objective = objective;
        this.initialiseBoardState();
    }

    /**
     * Construct a game for a given level of difficulty.
     * This chooses a new objective and creates a new instance of
     * the game at the given level of difficulty.
     *
     * @param difficulty The difficulty of the game.
     */
    public WalkTheDog(int difficulty){
        this(Objective.newObjective(difficulty));
    }

    /**
     * Initialise the board, required dog and owner locations and locations of
     * each of the pieces on the board.
     */
    public void initialiseBoardState() {
        String initState = this.objective.getInitialState();
        // initialise board
        for (int i = 0; i < 16; i++) {
            this.board[i] = State.EMPTY;
        }
        // Make tree
        String relevantSubstring = getRelevantSubstring(initState, 'T');
        if (!relevantSubstring.equals("")) {
            tree = new Location(relevantSubstring);
            this.setState(tree, State.TREE);
        }
        // Make cats
        relevantSubstring = getRelevantSubstring(initState, 'C');
        if (!relevantSubstring.equals("")) {
            cat1 = new Location(relevantSubstring.substring(0, 2));
            this.setState(cat1, State.CAT);
            if (relevantSubstring.length()==4) {
                cat2 = new Location(relevantSubstring.substring(2));
                this.setState(cat2, State.CAT);
            }
        }
        // Make required dogs
        relevantSubstring = getRelevantSubstring(initState, 'D');
        if (!relevantSubstring.equals("")) {
            int no_of_dogs = relevantSubstring.length()/2;
            requiredDogLocs = new Location[no_of_dogs];
            for (int i = 0; i < no_of_dogs; i++) {
                requiredDogLocs[i] = new Location(relevantSubstring.substring(2*i, 2*(i+1)));
            }
        } else
            requiredDogLocs = new Location[0];
        // Make required owners
        relevantSubstring = getRelevantSubstring(initState, 'O');
        if (!relevantSubstring.equals("")) {
            int no_of_owners = relevantSubstring.length()/2;
            requiredOwnerLocs = new Location[no_of_owners];
            for (int i = 0; i < no_of_owners; i++) {
                requiredOwnerLocs[i] = new Location(relevantSubstring.substring(2*i, 2*(i+1)));
            }
        } else
            requiredOwnerLocs = new Location[0];
    }

    /**
     * A helper method for initialiseBoardState returning the relevant substring
     * of the objective given a character.
     * @param objective The objective string
     * @param letter Either 'T', 'C', 'D' or 'O'
     * @return The relevant substring or "" if there is none.
     */
    public static String getRelevantSubstring(String objective, char letter) {
        String order = "TCDO";
        int index = objective.indexOf(letter);
        if (index == -1)
            return "";
        int start = index + 1;
        int end = -1;
        for (int i = order.indexOf(letter) + 1; i < 4; i++) {
            end = objective.indexOf(order.charAt(i));
            if (end != -1)
                break;
        }
        if (end == -1)
            end = objective.length();
        return objective.substring(start, end);
    }

    public Objective getObjective() {
        return this.objective;
    }

    public Piece[] getPieces() {return this.pieces;}

    public Location getTree(){
        return this.tree;
    }

    public Location getCat1() {
        return this.cat1;
    }

    public Location getCat2() {
        return this.cat2;
    }

    public Location[] getRequiredDogLocs() {
        return this.requiredDogLocs;
    }

    public Location[] getRequiredOwnerLocs() {
        return this.requiredOwnerLocs;
    }

    /**
     * Returns the dog placement string of the current board state
     * In the same format as a regular solution string but excluding
     * all pieces not yet placed.
     * @return The piece placement string of the current board state
     */
    public String getPlacements() {
        String ret = "";
        for (Piece piece : this.pieces) {
            if (piece.onBoard())
                ret += piece.getPlacement();
        }
        return ret;
    }

    /**
     * Print out the board state. May be useful for debugging.
     */
    public void printBoardState() {
        for (int i = 0; i < 16; i++) {
            System.out.print(this.board[i] + " ");
            if (i % 4 == 3)
                System.out.println("");
        }
    }

    /**
     * Returns state of board at given location, assuming the location is valid.
     *
     * @param loc: the location in question
     * @return the state at the given location
     */
    public State getState(Location loc) {
        return this.board[loc.toPosition()];
    }

    /**
     * Set the state of a given location on the board to a given state.
     * Assumes the given location is a valid location.
     *
     * @param loc The board location to update
     * @param state The new state of loc
     */
    public void setState(Location loc, State state) {
        this.board[loc.toPosition()] = state;
    }

    /**
     * Return dog-owner piece of given leash length.
     * A leash length of 0 indicates the single green dog.
     * @param leashLength The leash length
     * @return the piece with a leash of length leashLength
     */
    public Piece getPiece(int leashLength) {
        assert leashLength <= 3 && leashLength >=0;
        return this.pieces[3-leashLength];
    }

    /**
     * Checks whether a given placement string of a single dog piece is
     * well formed based on the following conditions:
     * 1 - it is either 2 or 4 characters in length
     * 2 - all characters are '0', '1', '2' or '3'
     *
     * @param placement string to check
     * @return True if placement string is well formed, False otherwise
     */
    public static boolean isPlacementWellFormed(String placement) {
        boolean alphacheck = true;
        Set<String> alphabet = Set.of("0","1","2","3");

        for (String s:placement.split("")) {
            alphacheck = alphacheck && alphabet.contains(s);
        }

        return (placement.length() == 2 || placement.length() == 4) && alphacheck;
    }


    /**
     * Returns whether or not a given placement string allows for a valid leash
     * based on the following conditions:
     * 1 - the placement string is well formed (see README.md)
     * 2 - the leash must be 'taut', namely the Manhattan distance must be
     *     equal to the leash length
     * 3 - the leash may not be diagonal
     * 4 - the leash may bend at 90 degrees around a tree but otherwise must be
     *     straight
     * Note that the single dog should only be valid if the placement string is
     * of length 2
     *
     * Note that this method may require you to know the location of the tree
     * on the current game board.  To access this you can write:
     *      Location treeLoc = this.getTree();
     *
     * @param placement The placement string
     * @param leashLength The leash length of the piece
     * @return True if the placement string abides by the conditions and False
     * otherwise
     */
    public boolean checkLeash(String placement, int leashLength) {
        String[] locArr = splitLoc(placement);
        Location dog = new Location(locArr[0]);
        Location owner = new Location(locArr[1]);

        return isPlacementWellFormed(placement)
                && (dog.manhattanDistance(owner) == leashLength)
                && checkTree(dog, owner, leashLength);
    }

    // Splits a placement string into owner and dog pieces
    private static String[] splitLoc(String placement) {
        String[] pl = placement.split("");
        if (pl.length == 4) {
            return new String[] {pl[0] + pl[1], pl[2] + pl[3]};
        } else if (pl.length == 2) {
            return new String[] {placement, placement};
        }else {
            return new String[] {"55", "55"};
        }
    }

    // Checks if the leash is straight and if it is then checks if the tree is
    // in the correct manhattan distance from both (forcing a 90-degree angle)
    private boolean checkTree(Location dog, Location owner, int max) {
        if (dog.euclideanDistance(owner) == max*max) {
            return true; // Only straight leashes have the property Euclidean = Manhattan
        } else {
            Location tree = this.getTree();
            return tree.manhattanDistance(owner) < max && tree.manhattanDistance(owner) > 0
                    && tree.manhattanDistance(dog) < max && tree.manhattanDistance(dog) > 0;
        }
    }


    /**
     * Returns whether or not a given location conflicts with (ie occupies the
     * same location as) one of the leashes already placed on the board.
     * Have a look at the Piece class to find out how the leash for each piece
     * is stored.
     *
     * Note that you may need to use some of the getter methods of this class
     * and the Piece and Location classes. Have a look at how toPosition() is
     * used in the getState and setState methods above to see how to use
     * instance methods.
     *
     * @param loc: the location to be checked
     * @return True if the given location conflicts with a leash on the board,
     * False otherwise
     */
    public boolean conflictsWithLeash(Location loc) {
        boolean conflicts = false;
        for (Piece p: pieces) {
            for (Location l: p.getLeash()) {
                conflicts = conflicts || l.equals(loc);
            }
        }
        return conflicts;
    }

    /**
     * Returns whether or not the position of the owner in a given
     * placement string is a valid based on the following conditions:
     * 1 - The location is on the board
     * 2 - The location is not on top of an already placed tree, owner, cat,
     *     dog or required dog position
     * 3 - The location does not conflict with a leash
     *
     * @param owner The owner placement string
     * @return True if placement string is a valid owner location, False
     * otherwise.
     */
    public boolean isOwnerLocationValid(String owner) {
        if (!isPlacementWellFormed(owner)) {
            return false;
        }

        Location o = new Location(owner);
        boolean conflicts = false;

        for (Piece p: pieces) {
            conflicts = conflicts || p.getDogLoc().equals(o) || p.getOwnerLoc().equals(o);
        }
        for (Location l: requiredDogLocs) {
            conflicts = conflicts || l.equals(o);
        }

        return !tree.equals(o) && !cat1.equals(o)
                && !cat2.equals(o) && !conflictsWithLeash(o) && !conflicts;
    }

    /**
     * Returns whether or not the position of the dog in a given placement
     * string is valid based on the following conditions:
     * 1 - The location is on the board
     * 2 - The location is not adjacent to cat, dog or required dog position
     * 3 - The location is not on top of an already placed tree, owner, cat, dog
     *     or required owner position
     * 4 - The location does not conflict with a leash
     *
     * @param dog The dog placement string
     * @return True if placement string is a valid dog location, False otherwise.
     */
    public boolean isDogLocationValid(String dog) {
        if (!isPlacementWellFormed(dog)) {
            return false;
        }

        Location d = new Location(dog);
        boolean conflicts = false;

        for (Piece p: pieces) {
            conflicts = conflicts || (p.getDogLoc().manhattanDistance(d) <= 1) || p.getOwnerLoc().equals(d);
        }
        for (Location l: requiredOwnerLocs) {
            conflicts = conflicts || l.equals(d);
        }
        for (Location l: requiredDogLocs) {
            conflicts = conflicts || (l.manhattanDistance(d) == 1);
        }

        return !tree.equals(d) && !(cat1.manhattanDistance(d) <= 1)
                && !(cat2.manhattanDistance(d) <= 1) && !conflictsWithLeash(d) && !conflicts;
    }


    /**
     * Assuming a valid dog/owner placement string, return an array of locations
     * containing the locations of the leash.
     * A leash can be found according to the following conditions:
     * 1 - unless bent around a tree, leashes must always be straight and either
     *     horizontal or vertical (ie not diagonal)
     * 2 - leashes may bend around a tree at a 90 degree angle
     *
     * The returned array should be of length leashLength + 1 with elements
     * being the locations of the leash listed from the position of the dog to
     * the position of the owner.
     *
     * For example, for placement "0003" and treeLoc (-1, -1), the function should return
     *    [(0, 0), (0, 1), (0, 2), (0, 3)]
     * while the placement "1122" should only be given if the treeLoc is either
     * (1, 2) or (2, 1), in which case it should return
     *    [(1, 1), (1, 2), (2, 2)] or
     *    [(1, 1), (2, 1), (2, 2)] respectively.
     * In the case of a two character string (indicating the placement of the
     * single green dog) a one-element array should be returned. For example the
     * input of placement: "00" should return [(0, 0)].
     *
     * Note that (x, y) has been used to denote a Location with coordinates x
     * and y.
     * Note also that this method should work for any coordinates, do not
     * restrict it to a 4x4 board only.
     *
     * @param placement: the placement string of the piece
     * @param treeLoc: the location of the tree or (-1, -1) if the tree is not on the board
     * @return an array containing the locations of the leash from the dog
     * location to the owner location
     */
    public static Location[] findLeash(String placement, Location treeLoc) {
        String[] place = splitLoc(placement);
        Location dog = new Location(place[0]);
        Location owner = new Location(place[1]);
        Location[] middle;

        if (dog.manhattanDistance(owner) <= 0) {
            return new Location[] {dog};
        }

        if (dog.manhattanDistance(treeLoc) < dog.manhattanDistance(owner) &&
                owner.manhattanDistance(treeLoc) < dog.manhattanDistance(owner) &&
                !treeLoc.offBoard()) {
            middle = concatenate(concatenate(straightLine(dog, treeLoc), new Location[] {treeLoc}), straightLine(treeLoc, owner));
        } else {
            middle = straightLine(dog, owner);

            if (dog.toPosition() > owner.toPosition()) {
                middle = reverse(middle);
            }

            if (dog.euclideanDistance(owner) != dog.manhattanDistance(owner) * dog.manhattanDistance(owner)) {
                middle = new Location[0];
            }
        }

        return concatenate(concatenate(new Location[]{dog}, middle), new Location[]{owner});
    }

    // Constructs a point between two locations
    private static Location[] straightLine(Location xp, Location yp) {
        Location[] ls = new Location[xp.manhattanDistance(yp)-1];
        Location x; Location y;

        if (xp.toPosition() > yp.toPosition()) {
            x = yp; y = xp;
        } else {
            x = xp; y = yp;
        }

        if (x.getX() == y.getX()) {
            for (int i = 0; i < ls.length; i++) {
                ls[i] = new Location(x.getX()+""+(x.getY()+i+1));
            }
        }
        else if (x.getY() == y.getY()) {
            for (int i = 0; i < ls.length; i++) {
                ls[i] = new Location((x.getX()+i+1)+""+x.getY());
            }
        }
        return ls;
    }

    // Concatenates Location Arrays
    private static Location[] concatenate(Location[] a, Location[] b) {
        Location[] l = new Location[a.length+b.length];
        for (int i = 0; i < a.length; i++) {
            l[i] = a[i];
        }
        for (int i = 0; i < b.length; i++) {
            l[i+a.length] = b[i];
        }
        return l;
    }

    // Reverse Location Arrays
    private static Location[] reverse(Location[] a) {
        Location[] b = new Location[a.length];
        for (int i = 0; i < a.length; i++) {
            b[a.length - i - 1] = a[i];
        }
        return b;
    }


    /**
     * Returns whether or not a given placement allows for a valid leash
     * (excluding the locations of the owner and dog on the leash)
     * based on the following conditions:
     *
     * 1 - the placement string is well formed (see README.md)
     * 2 - the leash must be 'taut', namely the Manhattan distance must be
     *     equal to the leash length
     * 3 - the leash may not be diagonal
     * 4 - the leash may bend at 90 degrees around a tree but otherwise must be
     *     straight
     * 5 - the leash may not pass over cats, dogs, owners or required dogs or owners
     * 6 - the leash must not cross another leash
     *
     * Note that there is no requirement to confirm that the dog and owner
     * positions are valid.
     *
     * @param placement The placement string
     * @param leashLength The leash length of the piece
     * @return True if the placement string yields a valid leash, False
     * otherwise
     */
    public boolean isLeashValid(String placement, int leashLength) {
        Location[] leash = findLeash(placement, tree);
        Location l = new Location("55");
        boolean isValid = true;

        if (!(leashLength == leash.length - 1) || !isPlacementWellFormed(placement)) {
            return false;
        }

        isValid = isValid && !leash[0].equals(tree) && !leash[leashLength].equals(tree);

        for (int i = 1; i < leash.length - 1; i++) {
            l = leash[i];
            isValid = isValid && !l.equals(cat1) && !l.equals(cat2) && !conflictsWithLeash(l);

            for (Location d: requiredDogLocs) {
                isValid = isValid && !l.equals(d);
            }
            for (Location o: requiredOwnerLocs) {
                isValid = isValid && !l.equals(o);
            }
            for (Piece p: pieces) {
                isValid = isValid && !l.equals(p.getDogLoc()) && !l.equals(p.getOwnerLoc());
            }
        }

        return isValid;
    }

    /**
     * Return whether or not a given placement string is a valid placement
     * for the given piece on the current board.  That is, we require:
     * 1 - a well formed placement
     * 2 - the piece to not currently be placed on the board
     * 3 - the dog location of the piece to be valid
     * 4 - if the piece has an owner the owner location and leash must also be
     *     valid
     *
     * @param piece The piece to be placed
     * @param placement The placement string
     * @return True if the placement string is valid, False otherwise
     */
    public boolean isPlacementValid(Piece piece, String placement) {
        if (!isPlacementWellFormed(placement))
            return false;
        if (piece.onBoard())
            return false; // piece is already placed, it should be removed before being moved to a new position
        if (placement.length() == 2)
            return this.isDogLocationValid(placement);
        if (this.isDogLocationValid(placement.substring(0, 2)) && this.isOwnerLocationValid(placement.substring(2, 4)))
            return this.isLeashValid(placement, piece.getLeashLength());
        return false;
    }

    /**
     * Returns whether or not a given string is a solution to the current
     * objective based on the following conditions:
     * 1 - All 4 pieces are placed on the board in valid positions
     * 2 - All required owner locations and dog locations are satisfied
     *
     * @param placements solution string to check
     * @return True if the placement string is a solution to the objective
     * of the board state, False otherwise
     */
    public boolean isSolution(String placements) {
        if (placements.length() != 14) {
            return false;
        }

        String[][] pieceMaster = splitPlacementString(placements);
        List<String> dogLocs = Arrays.asList(pieceMaster[1]);
        List<String> ownerLocs = Arrays.asList(pieceMaster[2]);

        boolean isSol = true;

        // Check if each required location is satisfied
        for (Location d: requiredDogLocs) {
            isSol = isSol && dogLocs.contains(d.toString());
        }
        for (Location o: requiredOwnerLocs) {
            isSol = isSol && ownerLocs.contains(o.toString());
        }

        // Determine if placements don't clash with objective/leash is correct length
        for (int i = 0; i < 4; i++) {
            Location d = new Location(pieceMaster[1][i]);
            Location o = new Location(pieceMaster[2][i]);
            final int md = d.manhattanDistance(o);
            Piece pe = new Piece(md);
            isSol = isSol && isPlacementValid(pe, pieceMaster[0][i]);
            isSol = isSol && (md == (3 - i));
        }

        // Checks that owner and dog locations don't clash
        pieceMaster[2][3] = "";
        isSol = isSol && !repeats(concatenate(pieceMaster[1], pieceMaster[2]));

        // Checks if dogs are not adjacent
        List<Location> dL = dogLocs.stream().map(Location::new).collect(Collectors.toList());
        for (Location l1: dL) {
            for (Location l2: dL) {
                isSol = isSol && !(l1.manhattanDistance(l2) == 1);
            }
        }

        return isSol;
    }

    // Returns a list of each piece as a placement string, dogs are indexed at 1, owners at 2
    private String[][] splitPlacementString(String placements) {
        String[] parr = placements.split("");
        String[][] retarr = new String[3][4];
        final int c = parr.length - 2;

        retarr[0][3] = parr[c]+parr[c+1]; retarr[1][3] = parr[c]+parr[c+1]; retarr[2][3] = parr[c]+parr[c+1];

        for (int i = 0; i < parr.length - 2; i+=4) {
            retarr[0][i/4] = parr[i]+parr[i+1]+parr[i+2]+parr[i+3];
            retarr[1][i/4] = parr[i]+parr[i+1];
            retarr[2][i/4] = parr[i+2]+parr[i+3];
        }

        return retarr;
    }

    // Checks if an element occurs twice in an array
    private boolean repeats(Object[] arr) {
        for (int i = 0; i < arr.length; i++) {
            for (int j = i+1; j < arr.length; j++) {
                if (arr[i].equals(arr[j])) {
                    return true;
                }
            }
        }
        return false;
    }

    // Concatenates two string arrays (Generic types don't really work)
    private static String[] concatenate(String[] a, String[] b) {
        String[] l = new String[a.length+b.length];
        for (int i = 0; i < a.length; i++) {
            l[i] = a[i];
        }
        for (int i = 0; i < b.length; i++) {
            l[i+a.length] = b[i];
        }
        return l;
    }

    /**
     * IMPORTANT!!!! THIS METHOD WAS NOT COMPLETED, BUT ONLY ATTEMPTED
     *
     * Returns the unique solution string to the boards objective.
     * The format of this string is described in the README.
     *
     * @return The solution string of the game
     */
    public String solve() {
        String solution = "";

        final int[] leftovers = new int[]{4 - requiredDogLocs.length, 3 - requiredOwnerLocs.length};

        // Step 1 - Get all possible Dog Locations
        List<Location> possibleDogLocs = getPossibleLocations(true, List.of());

        long dogPerms = choose(possibleDogLocs.size(), leftovers[0]);
        if (dogPerms < 4) {
            return "";
        }
        List<Permutation> perms = permutate(possibleDogLocs, leftovers[0], List.of(requiredDogLocs), true);

        // Step 2 - Get all possible owner locations based on dog locations
        for (Permutation dp: perms) {
            dp.developSubPermutation(leftovers[1], null);

            // Step 3 - Get all possible leash permutations based on dog/owner locations
            for (Permutation op: dp.subPerms) {
                op.developSubPermutation(0, dp.locs);

                // Step 4 - There should be only one possible leash placement
                if (op.subPerms.size() != 0) {
                    solution = op.subPerms.get(0).placement;
                }
            }
        }

        return solution;
    }

    private List<Location> getPossibleLocations(boolean isDog, List<Location> perms) {
        boolean[] eliminate = new boolean[16];
        List<Location> possible = new LinkedList<>();

        if (!cat1.offBoard()) {
            for (int i : splat(cat1.toPosition(), isDog)) {
                eliminate[i] = true;
            }
        }
        if (!cat2.offBoard()) {
            for (int i: splat(cat2.toPosition(), isDog)) {
                eliminate[i] = true;
            }
        }
        for (Location l: requiredDogLocs) {
            System.out.println(l.toPosition());
            for (int i: splat(l.toPosition(), isDog)) {

                eliminate[i] = true;
            }
        }
        for (Location l: requiredOwnerLocs) {
            eliminate[l.toPosition()] = true;
        }
        if (!tree.offBoard()) { eliminate[tree.toPosition()] = true; }
        for (Location l: perms) {
            for (int i: splat(l.toPosition(), isDog)) {
                eliminate[i] = true;
            }
        }

        for (int i = 0; i < 16; i++) {
            if (eliminate[i]) {
                possible.add(new Location(i));
            }
        }

        return possible;
    }

    // Every cat and dog peice creates a 'splat' on the board of locations other dogs cannot touch
    private int[] splat(int pos, boolean isDog) {
        if (isDog) {
            int[] positions = new int[]{ pos, pos-1, pos+1, pos-4, pos+4 };
            if (pos % 4 == 0) { positions[1] = pos; }
            if (pos % 4 == 3) { positions[2] = pos; }
            if (pos <= 4) { positions[3] = pos; }
            if (pos >= 12) { positions[4] = pos; }
            return positions;
        }
        else {
            return new int[]{ pos };
        }
    }

    // Calculates a factorial function
    private int fac(int n) {
        int ret = 1;
        for (int i = 1; i <= n; i++) {
            ret *= i;
        }
        return ret;
    }

    // Calculates a choose function
    private int choose(int n, int k) {
        return fac(n) / (fac(k) * fac(n-k));
    }

    private List<Permutation> permutate(List<Location> locs, int number, List<Location> fixed, boolean isDog) {
        // TODO Permutations

        List<Permutation> out = new LinkedList<>();

        for (Location l: locs) {
            //out.add(
            //        new Permutation(
                            //isDog,
                            //Combine with fixed

            //        )
            //);
        }

        // Account for fact that req positions are involved
        // ADD REQUIRED POS HERE

        return null;
    }

    private class Permutation {
        boolean dogPerm;
        List<Location> locs;
        String placement;
        public List<Permutation> subPerms;

        Permutation(String pls) {
            this.placement = pls;
        }

        Permutation(boolean dogPerm, List<Location> locations) {
            this.locs = locations;
            this.dogPerm = dogPerm;
        }

        protected void developSubPermutation(int leftovers, List<Location> dogs) {
            // Permute on Dog locations (Develop owners)
            if (dogPerm) {
                List<Location> possibleOwnerLocs = getPossibleLocations(false, locs);

                long oPerms = choose(possibleOwnerLocs.size(), leftovers);
                if (oPerms < 3) {
                    subPerms = List.of();
                } else {
                    subPerms = permutate(possibleOwnerLocs, leftovers, List.of(requiredOwnerLocs), false);
                }
            }
            // Permute on Owner locations (Develop leashes)
            else {
                // TODO Permute on Leash Locations - Eliminate bad ones
                boolean[][] validPlacements = new boolean[3][4];

                for (Location o: locs) {
                    int index = locs.indexOf(o);
                    int c = 0;
                    for (Location d: dogs) {
                        if (isLeashValid(d.toString()+o.toString(), o.manhattanDistance(d))) {
                            validPlacements[index][c] = true;
                        }
                        c++;
                    }
                }

                // The structure of the validPlacements Array is as below (example):
                //      O1  O2  O3  O4
                // D1 | T   F   T   F
                // D2 | T   F   F   T
                // D3 | T   F   F   F
                // Thus the only valid placement is one that has exactly one true in each row and column
            }
        }
    }
}

