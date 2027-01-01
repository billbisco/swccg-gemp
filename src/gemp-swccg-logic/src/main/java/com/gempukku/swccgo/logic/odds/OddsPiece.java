package com.gempukku.swccgo.logic.odds;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;

/** A character on table: where it is, what it carries and whether it is missing. Its numbers are the printed ones. */
public final class OddsPiece {
    private final PhysicalCard _card;
    private final OddsSide _owner;
    private volatile int _site;
    private volatile boolean _missing;
    private volatile PhysicalCard _weapon;
    private volatile PhysicalCard _trap;
    private volatile int _movedInTurn;
    private volatile int _firedInTurn = -1;

    public OddsPiece(PhysicalCard card, OddsSide owner, int site) {
        _card = card;
        _owner = owner;
        _site = site;
    }

    public PhysicalCard getCard() {
        return _card;
    }

    public OddsSide getOwner() {
        return _owner;
    }

    public String getTitle() {
        return _card.getBlueprint().getTitle();
    }

    /** 0 to 2, from Dense Forest to Ancient Forest. */
    public int getSite() {
        return _site;
    }

    public void setSite(int site) {
        _site = site;
    }

    /** A missing character is inactive: no presence, no weapon fire, and its destiny number does not count. */
    public boolean isMissing() {
        return _missing;
    }

    public void setMissing(boolean missing) {
        _missing = missing;
        _card.setMissing(missing);
    }

    public PhysicalCard getWeapon() {
        return _weapon;
    }

    public void setWeapon(PhysicalCard weapon) {
        _weapon = weapon;
    }

    /** What the weapon it carries does, or null without one. */
    public OddsCard getWeaponCard() {
        return _weapon == null ? null : OddsCard.forBlueprint(_weapon.getBlueprintId(true));
    }

    /** The Program Trap on this droid, or null. */
    public PhysicalCard getTrap() {
        return _trap;
    }

    public void setTrap(PhysicalCard trap) {
        _trap = trap;
    }

    /** The turn in which it last moved; a character moves once a turn. */
    /** The turn this character last fired its weapon in: once a turn. */
    public int getFiredInTurn() {
        return _firedInTurn;
    }

    public void setFiredInTurn(int turn) {
        _firedInTurn = turn;
    }

    public int getMovedInTurn() {
        return _movedInTurn;
    }

    public void setMovedInTurn(int turn) {
        _movedInTurn = turn;
    }

    public int getDestiny() {
        return destiny(_card);
    }

    /** Printed ability; 0 for a droid. */
    public int getAbility() {
        return ability(_card);
    }

    /** What a weapon destiny has to be over: ability, so 0 for a droid. */
    public int getDefenseValue() {
        return getAbility();
    }

    public boolean isDroid() {
        return isDroid(_card);
    }

    public boolean isWarrior() {
        return _card.getBlueprint().hasIcon(Icon.WARRIOR);
    }

    public boolean isScout() {
        return _card.getBlueprint().hasKeyword(Keyword.SCOUT);
    }

    /** Program Trap may not be deployed on R2-D2 or C-3PO. */
    public boolean canBeTrapped() {
        String title = getTitle();
        return isDroid() && _trap == null && !title.startsWith("C-3PO") && !isArtoo(_card);
    }

    /** What its printed text adds when it fires a character weapon (Janse, Greeve). */
    public int getAim() {
        String id = _card.getBlueprintId(true);
        return OddsCard.CORPORAL_JANSE.equals(id) || OddsCard.LIEUTENANT_GREEVE.equals(id) ? 1 : 0;
    }

    public boolean isHan() {
        return OddsCard.HAN_SOLO.equals(_card.getBlueprintId(true));
    }

    /**
     * The destiny number of a card. R2-D2 (2 or 5) and Artoo (1 or 6) print two, and their owner chooses; here it is
     * always the higher one.
     */
    public static int destiny(PhysicalCard card) {
        if (card == null)
            return 0;
        Float destiny = card.getBlueprint().getDestiny(), other = card.getBlueprint().getAlternateDestiny();
        return Math.max(destiny != null ? Math.round(destiny) : 0, other != null ? Math.round(other) : 0);
    }

    /** R2-D2 under either of his names. */
    public static boolean isArtoo(PhysicalCard card) {
        String id = card.getBlueprintId(true);
        return OddsCard.ARTOO.equals(id) || OddsCard.R2_D2.equals(id);
    }

    public boolean isMiningDroid() {
        String id = _card.getBlueprintId(true);
        return OddsCard.LIN_V8K.equals(id) || OddsCard.LIN_V8M.equals(id);
    }

    public boolean isEmperor() {
        return OddsCard.EMPEROR_PALPATINE.equals(_card.getBlueprintId(true));
    }

    public static int ability(PhysicalCard card) {
        if (isDroid(card) || !card.getBlueprint().hasAbilityAttribute())
            return 0;
        Float ability = card.getBlueprint().getAbility();
        return ability != null ? Math.round(ability) : 0;
    }

    public static boolean isDroid(PhysicalCard card) {
        return card.getBlueprint().isCardType(CardType.DROID);
    }

    public static int deployCost(PhysicalCard card) {
        Float cost = card.getBlueprint().getDeployCost();
        int printed = cost != null ? Math.round(cost) : 0;
        // Luke Skywalker, Jedi Knight: "Deploys -3 to Home One or Endor", and every site here is on Endor
        return OddsCard.LUKE_SKYWALKER_JEDI_KNIGHT.equals(card.getBlueprintId(true)) ? printed - 3 : printed;
    }

    public static boolean isUnique(PhysicalCard card) {
        return card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE;
    }

    @Override
    public String toString() {
        return getTitle() + " at site " + _site + (_missing ? " (missing)" : "");
    }
}
