package com.gempukku.swccgo.logic.lightsaber;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** One duelist of a lightsaber match: the character and lightsaber, and how they stand. */
public final class Duelist {
    /** A destiny drawn (or a combat card used) in an exchange. */
    public static final class Destiny {
        private final DuelShownCard _card;
        private volatile float _value;
        private volatile boolean _canceled;

        public Destiny(DuelShownCard card, float value) {
            _card = card;
            _value = value;
        }

        public DuelShownCard getCard() {
            return _card;
        }

        public float getValue() {
            return _value;
        }

        public void setValue(float value) {
            _value = value;
        }

        public boolean isCanceled() {
            return _canceled;
        }

        public void cancel() {
            _canceled = true;
        }

        public boolean isCombatCard() {
            return "combat".equals(_card.source());
        }
    }

    /** Something else that counts in a total: power, a bonus, a card. */
    public record Extra(String label, float value) {
    }

    private final String _seat;
    private final String _id;
    private final String _name;
    private final String _characterBlueprintId;
    private final String _lightsaberBlueprintId;
    private final boolean _ai;
    private int _power;
    private int _ability;
    private int _defense;
    private int _combatBonus;
    private int _duelBonus;
    private int _strikeBonus;

    private volatile PhysicalCard _character;
    private volatile PhysicalCard _lightsaber;
    private volatile PhysicalCard _terminal;
    private volatile boolean _lightsaberThrown;
    private volatile int _rounds;
    private volatile boolean _perkUsed;
    private volatile Attack _lastAttack;
    private volatile int _presses;
    private volatile boolean _drew;
    /** Cards of this deck the duelist has seen, and those everybody has seen since they were last hidden in a hand. */
    private final Set<PhysicalCard> _seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private final Set<PhysicalCard> _seenByAll = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    /** Cards of this deck only the other duelist has seen, besides those everybody has. */
    private final Set<PhysicalCard> _seenByOther = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private volatile List<PhysicalCard> _combatCards = List.of();
    private volatile List<Destiny> _destinies = List.of();
    private volatile List<Extra> _extras = List.of();

    public Duelist(String seat, String id, String name, String characterBlueprintId, String lightsaberBlueprintId, boolean ai) {
        _seat = seat;
        _id = id;
        _name = name;
        _characterBlueprintId = characterBlueprintId;
        _lightsaberBlueprintId = lightsaberBlueprintId;
        _ai = ai;
    }

    public Duelist numbers(int power, int ability, int defense) {
        _power = power;
        _ability = ability;
        _defense = defense;
        return this;
    }

    /** What is added in lightsaber combat, in a duel, and to each strike destiny. */
    public Duelist bonuses(int combat, int duel, int strike) {
        _combatBonus = combat;
        _duelBonus = duel;
        _strikeBonus = strike;
        return this;
    }

    public String getSeat() {
        return _seat;
    }

    /** "luke", "vader" ... */
    public String getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

    public String getCharacterBlueprintId() {
        return _characterBlueprintId;
    }

    public String getLightsaberBlueprintId() {
        return _lightsaberBlueprintId;
    }

    public boolean isAi() {
        return _ai;
    }

    public int getPower() {
        return _power;
    }

    public int getAbility() {
        return _ability;
    }

    /** The defense value now: Lord Vader's lightsaber makes 2 of his. */
    public int getDefense() {
        return _lightsaberThrown ? _defense - 2 : _defense;
    }

    public int getCombatBonus() {
        return _combatBonus;
    }

    public int getDuelBonus() {
        return _duelBonus;
    }

    public int getStrikeBonus() {
        return _strikeBonus;
    }

    /** What is added in a duel: power or ability, whichever is higher. */
    public int getDuelNumber() {
        return Math.max(_power, _ability);
    }

    /** With a lightsaber, or with Force lightning. */
    public boolean canStrike() {
        return _lightsaberBlueprintId == null || !_lightsaberThrown;
    }

    public PhysicalCard getCharacter() {
        return _character;
    }

    public void setCharacter(PhysicalCard character) {
        _character = character;
    }

    /** The lightsaber, or null without one (any more). */
    public PhysicalCard getLightsaber() {
        return _lightsaberThrown ? null : _lightsaber;
    }

    public void setLightsaber(PhysicalCard lightsaber) {
        _lightsaber = lightsaber;
    }

    /** Traffic Control or Reactor Terminal: returns cards from hand to the Used Pile. */
    public PhysicalCard getTerminal() {
        return _terminal;
    }

    public void setTerminal(PhysicalCard terminal) {
        _terminal = terminal;
    }

    public boolean isLightsaberThrown() {
        return _lightsaberThrown;
    }

    public void setLightsaberThrown() {
        _lightsaberThrown = true;
    }

    /** Rounds won. */
    public int getRounds() {
        return _rounds;
    }

    public void winRound() {
        _rounds++;
    }

    /** Whether the special ability was used, this round or (Lord Vader's) in this match. */
    public boolean isPerkUsed() {
        return _perkUsed;
    }

    public void setPerkUsed(boolean perkUsed) {
        _perkUsed = perkUsed;
    }

    /** The attack this duelist made last: the next one must be another. */
    public Attack getLastAttack() {
        return _lastAttack;
    }

    public void setLastAttack(Attack lastAttack) {
        _lastAttack = lastAttack;
    }

    /** How often this duelist has pressed in this fight. */
    public int getPresses() {
        return _presses;
    }

    public void press() {
        _presses++;
    }

    /** The duelist sees this card of their deck: into hand, or as a combat card. Nobody else can tell where it goes from here. */
    public void sees(PhysicalCard card) {
        _seen.add(card);
        _seenByAll.remove(card);
        _seenByOther.remove(card);
    }

    /** The other duelist sees this card of the Reserve Deck, and nobody else. */
    public void showsToOther(PhysicalCard card) {
        _seenByOther.add(card);
    }

    /** Everybody sees this card: drawn for destiny or played. */
    public void shows(PhysicalCard card) {
        _seen.add(card);
        _seenByAll.add(card);
    }

    /**
     * Whether somebody who has paid attention knows this card in a pile. The deck is never shuffled after the start, so
     * whoever has seen a card go by knows where it is.
     * @param byAll true for what everybody knows, false for what its owner knows
     */
    public boolean isKnown(PhysicalCard card, boolean byAll) {
        return (byAll ? _seenByAll : _seen).contains(card) || (!byAll && "yoda".equals(_id) && card == _foreseen);
    }

    /** Whether the other duelist has seen this card, by itself or with everybody. */
    public boolean isKnownToOther(PhysicalCard card) {
        return _seenByAll.contains(card) || _seenByOther.contains(card);
    }

    private volatile PhysicalCard _foreseen;

    /** Yoda sees the card on top of his Reserve Deck. */
    public void foresees(PhysicalCard card) {
        _foreseen = card;
    }

    /** Face down under the character. */
    public List<PhysicalCard> getCombatCards() {
        return _combatCards;
    }

    public void addCombatCard(PhysicalCard card) {
        List<PhysicalCard> cards = new ArrayList<>(_combatCards);
        cards.add(card);
        _combatCards = List.copyOf(cards);
    }

    public void removeCombatCard(PhysicalCard card) {
        List<PhysicalCard> cards = new ArrayList<>(_combatCards);
        cards.remove(card);
        _combatCards = List.copyOf(cards);
    }

    /** The destinies of this exchange, canceled ones too. */
    public List<Destiny> getDestinies() {
        return _destinies;
    }

    /** From here on there is a total, even 0 when no card was left to draw. */
    public void startDrawing() {
        _drew = true;
    }

    public void addDestiny(Destiny destiny) {
        _drew = true;
        List<Destiny> destinies = new ArrayList<>(_destinies);
        destinies.add(destiny);
        _destinies = List.copyOf(destinies);
    }

    public List<Extra> getExtras() {
        return _extras;
    }

    public void addExtra(String label, float value) {
        List<Extra> extras = new ArrayList<>(_extras);
        extras.add(new Extra(label, value));
        _extras = List.copyOf(extras);
    }

    public void clearExchange() {
        _destinies = List.of();
        _extras = List.of();
        _presses = 0;
        _drew = false;
    }

    /** The total of this exchange, or null before anything was drawn. */
    public Float getTotal() {
        if (!_drew)
            return null;
        float total = 0;
        for (Destiny destiny : _destinies)
            if (!destiny.isCanceled())
                total += destiny.getValue();
        for (Extra extra : _extras)
            total += extra.value();
        return Math.max(0, total);
    }

    /** The highest (or lowest) destiny that counts, or null. */
    public Destiny getDestiny(boolean highest) {
        Destiny found = null;
        for (Destiny destiny : _destinies)
            if (!destiny.isCanceled() && (found == null || (highest ? destiny.getValue() > found.getValue() : destiny.getValue() < found.getValue())))
                found = destiny;
        return found;
    }

    /** The best combat card used that still counts, or null. */
    public Destiny getUsedCombatCard() {
        Destiny found = null;
        for (Destiny destiny : _destinies)
            if (!destiny.isCanceled() && destiny.isCombatCard() && (found == null || destiny.getValue() > found.getValue()))
                found = destiny;
        return found;
    }
}
