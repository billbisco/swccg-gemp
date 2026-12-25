package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Set 8: each older text is played where it differs from the current card. */
public class Set1108PlayedTests extends PlayedTextStateTestBase {
    /** Puts an objective on table without starting the game with it. */
    private static VirtualTableScenario withObjective(String player, String objective, HashMap<String, String> light, HashMap<String, String> dark) {
        var outside = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective", objective);
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
        var scn = new VirtualTableScenario(light, dark, 20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                player.equals(LS) ? outside : StartingSetup.NoLSShields, player.equals(DS) ? outside : StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveCardsToSideOfTable(player, player.equals(LS) ? scn.GetLSCard("objective") : scn.GetDSCard("objective"));
        scn.gameState().setObjectivePlayed(player, player.equals(LS) ? scn.GetLSCard("objective") : scn.GetDSCard("objective"));
        return scn;
    }

    // ---- 1108_4o, 1108_4o1 Bargaining Table

    @Test
    public void BargainingTableOlderTextsChangeForfeitAndDeployCost() {
        for (String id : List.of("1108_4o", "1108_4o1", "1108_4")) {
            // Murr Danod is a smuggler with deploy cost 3 and forfeit 3
            var scn = game(cards("table", id, "attark", "6_4", "laudica", "6_25", "smuggler", "12_18", "luke", LUKE), cards());
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
            for (String name : List.of("attark", "laudica", "smuggler")) {
                var alien = scn.GetLSCard(name);
                var printed = alien.getBlueprint();
                boolean costly = printed.getDeployCost() >= printed.getForfeit()
                        && (id.equals("1108_4o1") || !Filters.smuggler.accepts(scn.game(), alien));
                int all = id.equals("1108_4o") ? 2 : 1;
                scn.MoveCardsToLSHand(alien);
                assertEquals(id + name, printed.getDeployCost() - (costly ? all : 0), deployCost(scn, alien, light(scn)), 0);
                scn.MoveCardsToLocation(light(scn), alien);
                assertEquals(id + name, printed.getForfeit().intValue() + all + (costly ? 1 : 0), scn.GetForfeit(alien));
            }
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("luke"));
            assertEquals(scn.GetLSCard("luke").getBlueprint().getForfeit().intValue(), scn.GetForfeit(scn.GetLSCard("luke")));
        }
    }

    @Test
    public void BargainingTablePrintedDeploysAnAlienFreeToAJabbasPalaceSite() {
        for (String id : List.of("1108_4o", "1108_4o1", "1108_4")) {
            var scn = game(cards("table", id, "attark", "6_4", "chamber", "6_81"), cards());
            var table = scn.GetLSCard("table");
            var attark = scn.GetLSCard("attark");
            var chamber = scn.GetLSCard("chamber");
            scn.StartGame();
            scn.MoveLocationToTable(chamber);
            scn.MoveCardsToLSSideOfTable(table);
            ready(scn, LS, Phase.DEPLOY, 6);
            assertEquals(id, id.equals("1108_4o"), scn.LSCardActionAvailable(table, "free to a Jabba's Palace site"));
            if (!id.equals("1108_4o")) continue;
            inReserveDeck(scn, attark);
            int force = scn.GetLSForcePileCount();
            search(scn, LS, table, "free to a Jabba's Palace site", attark);
            chooseUntil(scn, LS, () -> scn.AwaitingDSDeployPhaseActions(), chamber);
            assertAtLocation(chamber, attark);
            assertEquals(force, scn.GetLSForcePileCount());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(table));
        }
    }

    // ---- 1108_11o Laudica, 1108_42o Nizuc Bek

    @Test
    public void LaudicaAndNizucBekPrintedMayDrawInsteadOfRetrieving() {
        for (boolean light : List.of(true, false)) {
            String player = light ? LS : DS;
            // the opponent drains at a location where the player has no icons
            var scn = game(cards("spy", "1108_11o", "drainer", LUKE, "hut", "1_134"), cards("spy", "1108_42o", "drainer", VADER, "junk", "1_284"));
            var spy = light ? scn.GetLSCard("spy") : scn.GetDSCard("spy");
            var site = light ? scn.GetDSCard("junk") : scn.GetLSCard("hut");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(light ? light(scn) : dark(scn), spy);
            scn.MoveCardsToLocation(site, light ? scn.GetDSCard("drainer") : scn.GetLSCard("drainer"));
            assertFalse(Filters.battleground.accepts(scn.game(), site));
            toTurn(scn, light ? DS : LS, Phase.CONTROL);
            if (light) scn.DSForceDrainAt(site);
            else scn.LSForceDrainAt(site);
            assertTrue(offeredBefore(scn, player, spy, "Draw top card of Reserve Deck", () -> !scn.IsActiveForceDrain()));
            int hand = light ? scn.GetLSHandCount() : scn.GetDSHandCount();
            use(scn, player, spy, "Draw top card of Reserve Deck");
            scn.PassAllResponses();
            assertEquals(hand + 1, light ? scn.GetLSHandCount() : scn.GetDSHandCount());
        }
    }

    @Test
    public void NizucBekPrintedDownloadsOrUsesJuriJuiceOncePerTurnAndBareDoesBoth() {
        for (String id : List.of("1108_42o", "1108_42")) {
            var scn = game(cards("luke", LUKE), cards("nizuc", id, "juice", "1_220", "matching", "9_121", "matching2", "9_121", "trooper", TROOPER));
            var nizuc = scn.GetDSCard("nizuc");
            scn.StartGame();
            scn.MoveCardsToLocation(dark(scn), nizuc);
            scn.MoveCardsToLocation(light(scn), scn.GetDSCard("trooper"));
            scn.MoveCardsToDSHand(scn.GetDSCard("juice"));
            // your own Force drain may be canceled, too
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(light(scn));
            useWhenOffered(scn, DS, nizuc, "Juri Juice");
            scn.PassAllResponses();
            assertFalse(scn.IsActiveForceDrain());
            scn.SkipToPhase(Phase.DEPLOY);
            inReserveDeck(scn, scn.GetDSCard("matching"));
            assertEquals(id, !id.endsWith("o"), scn.DSCardActionAvailable(nizuc));
        }
    }

    // ---- 1108_19o The Signal, 1108_45o Twi'lek Advisor

    @Test
    public void TheSignalAndTwilekAdvisorPrintedStartWithFourEffects() {
        for (boolean light : List.of(true, false)) {
            String player = light ? LS : DS;
            var names = List.of("e1", "e2", "e3", "e4", "e5");
            var scn = game(light ? cards("start", "1108_19o", "e1", "9_47", "e2", "9_46", "e3", "9_33", "e4", "9_45", "e5", "12_37") : cards(),
                    light ? cards() : cards("start", "1108_45o", "e1", "6_147", "e2", "6_143", "e3", "6_145", "e4", "6_146", "e5", "1106_40"));
            Function<String, PhysicalCardImpl> card = name -> light ? scn.GetLSCard(name) : scn.GetDSCard(name);
            scn.StartGame();
            assertTrue(scn.DecisionAvailable(player, "Choose starting interrupt"));
            if (light) scn.LSChooseCard(card.apply("start"));
            else scn.DSChooseCard(card.apply("start"));
            int taken = 0;
            for (int i = 0; i < 40 && scn.GetCurrentPhase() == Phase.PLAY_STARTING_CARDS; i++) {
                String next = null;
                for (String name : names)
                    if (next == null && card.apply(name).getZone() != Zone.HAND && mayChoose(scn, player, card.apply(name))) next = name;
                if (next != null) {
                    if (light) scn.LSChooseCard(card.apply(next));
                    else scn.DSChooseCard(card.apply(next));
                    taken++;
                }
                else if (scn.DecisionAvailable(player, "Deploy")) scn.PlayerChooseNo(player);
                else step(scn);
            }
            assertEquals(player, 4, taken);
        }
    }

    @Test
    public void TheSignalPrintedTakesAnyWeapon() {
        for (String id : List.of("1108_19o", "1108_19")) {
            // a starship weapon
            var scn = game(cards("signal", id, "cannon", "1_159", "blaster", "1_156"), cards());
            scn.StartGame();
            for (int i = 0; i < 10 && scn.GetCurrentPhase() == Phase.PLAY_STARTING_CARDS; i++) scn.PlayerPass(scn.GetDecidingPlayer());
            scn.MoveCardsToLSHand(scn.GetLSCard("signal"));
            ready(scn, LS, Phase.CONTROL, 3);
            inReserveDeck(scn, scn.GetLSCard("cannon"), scn.GetLSCard("blaster"));
            scn.LSPlayCard(scn.GetLSCard("signal"));
            for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetLSCard("blaster")); i++) step(scn);
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("blaster")));
            assertEquals(id, id.endsWith("o"), mayChoose(scn, LS, scn.GetLSCard("cannon")));
        }
    }

    @Test
    public void TwilekAdvisorPrintedDeploysAUniqueAlienForOneForce() {
        for (String id : List.of("1108_45o", "1108_45")) {
            var scn = game(cards(), cards("advisor", id, "labria", "1_184"));
            var labria = scn.GetDSCard("labria");
            scn.StartGame();
            for (int i = 0; i < 10 && scn.GetCurrentPhase() == Phase.PLAY_STARTING_CARDS; i++) scn.PlayerPass(scn.GetDecidingPlayer());
            scn.MoveCardsToDSHand(scn.GetDSCard("advisor"), labria);
            ready(scn, DS, Phase.CONTROL, 1);
            scn.DrainDSForcePileTo(1);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("advisor"), "from hand"));
            if (!id.endsWith("o")) continue;
            scn.DSPlayCard(scn.GetDSCard("advisor"), "from hand");
            chooseUntil(scn, DS, () -> labria.getZone() == Zone.AT_LOCATION, labria, dark(scn));
            assertEquals(0, scn.GetDSForcePileCount());
        }
    }

    // ---- 1108_20o The Time For Our Attack Has Come

    @Test
    public void TheTimeForOurAttackPrintedDeploysAFlagshipAndIsLostForAnAdditionalMove() {
        additionalMove(false);
    }

    /** Alderaan is 5 parsecs from Tatooine: too far for hyperspeed 4 once the hyperspeed +2 is lost with the card. */
    @Test
    public void TheTimeForOurAttackPrintedOffersNoAdditionalMoveThatNeedsItsLostHyperspeed() {
        additionalMove(true);
    }

    private static void additionalMove(boolean far) {
        var scn = game(cards("attack", "1108_20o", "effect", "1105_10", "first", "1_146", "second", "1_146", "ship", "9_80", "tatooine", "1_127", "alderaan", far ? "1_121" : "1_126"), cards());
        var attack = scn.GetLSCard("attack");
        var effect = scn.GetLSCard("effect");
        var ship = scn.GetLSCard("ship");
        var tatooine = scn.GetLSCard("tatooine");
        var alderaan = scn.GetLSCard("alderaan");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.StackCardsOn(effect, ship);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("first"));
        scn.MoveCardsToLSHand(attack, scn.GetLSCard("second"));
        ready(scn, LS, Phase.DEPLOY, 20);
        scn.LSDeployCard(scn.GetLSCard("second"));
        choose(scn, LS, tatooine);
        useWhenOffered(scn, LS, attack, null);
        chooseUntil(scn, LS, () -> scn.IsAttachedTo(ship, attack), ship, tatooine);
        assertAtLocation(tatooine, ship);
        assertEquals(ship.getBlueprint().getPower().intValue() + 2, scn.GetPower(ship));
        assertEquals(ship.getBlueprint().getHyperspeed().intValue() + 2, scn.GetHyperspeed(ship));
        assertEquals(5, immuneToAttritionLessThan(scn, ship), 0);
        stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(attack));
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(ship, alderaan);
        chooseUntil(scn, LS, () -> scn.AwaitingDSMovePhaseActions(), alderaan);
        assertAtLocation(alderaan, ship);
        scn.DSPass();
        assertEquals(!far, scn.LSCardActionAvailable(attack, "move again"));
        if (far) return;
        use(scn, LS, attack, "move again");
        chooseUntil(scn, LS, () -> scn.AwaitingDSMovePhaseActions(), tatooine);
        assertAtLocation(tatooine, ship);
        assertInZone(Zone.LOST_PILE, attack);
    }

    // ---- 1108_22o, 1108_22o1 Tusken Breath Mask

    private static float ability(VirtualTableScenario scn, PhysicalCardImpl site) {
        return query(scn).getTotalAbilityAtLocation(scn.gameState(), LS, site);
    }

    /** Watch Your Step's back has destiny 7. */
    private static VirtualTableScenario mask(String id, boolean flipped) {
        var scn = withObjective(LS, "10_26", cards("mask", id, "dash", "10_6", "jawa", "1_12", "luke", LUKE), cards("trooper", TROOPER, "vader", VADER, "alter", "1_234"));
        scn.GetLSCard("objective").setFlipped(flipped);
        return scn;
    }

    @Test
    public void TuskenBreathMaskPrintedAddsXEverywhereYouOccupyWhileOnlyAliensProvideAbility() {
        var scn = mask("1108_22o", true);
        var mask = scn.GetLSCard("mask");
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("dash"));
        scn.MoveCardsToLSHand(mask);
        ready(scn, LS, Phase.DEPLOY, 5);
        float alone = scn.GetLSCard("dash").getBlueprint().getAbility();
        assertEquals(alone, ability(scn, light(scn)), 0);
        // on any battleground location
        scn.LSDeployCard(mask);
        chooseUntil(scn, LS, () -> mask.getZone().isInPlay(), light(scn));
        scn.PassAllResponses();
        assertEquals(alone + 7, ability(scn, light(scn)), 0);
        assertEquals(0, ability(scn, dark(scn)), 0);
        assertTrue(query(scn).isImmuneToCardTitle(scn.gameState(), mask, Title.Alter));
        scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("luke"));
        assertEquals(alone, ability(scn, light(scn)), 0);
        scn.GetLSCard("objective").setFlipped(false);
    }

    @Test
    public void TuskenBreathMaskPrintedMayIgnoreUpToXBattleDamageOncePerTurn() {
        var scn = mask("1108_22o", true);
        var mask = scn.GetLSCard("mask");
        scn.AttachCardsTo(light(scn), mask);
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("jawa"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(light(scn));
        int damage = 0;
        for (int i = 0; i < 40 && !offered(scn, LS, mask, "Ignore battle damage"); i++) {
            damage = scn.IsReachedDamageSegment() ? scn.GetUnpaidLSBattleDamage() : 0;
            step(scn);
        }
        damage = Math.max(damage, scn.GetUnpaidLSBattleDamage());
        assertTrue(damage > 0);
        use(scn, LS, mask, "Ignore battle damage");
        while (scn.IsActiveBattle() && scn.GetCurrentDecision().getText().contains("esponse")) step(scn);
        assertEquals(Math.max(0, damage - 7), scn.IsActiveBattle() ? scn.GetUnpaidLSBattleDamage() : 0);
    }

    @Test
    public void TuskenBreathMaskErratumAddsXAtAChosenLocationForTheRestOfTheTurn() {
        var scn = mask("1108_22o1", true);
        var mask = scn.GetLSCard("mask");
        scn.MoveCardsToLSHand(mask);
        ready(scn, LS, Phase.DEPLOY, 5);
        scn.LSDeployCard(mask);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, mask);
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("jawa"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("dash"));
        float before = ability(scn, dark(scn));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(light(scn));
        // a location you occupy, not only the one of the battle
        search(scn, LS, mask, "Add X to total ability", dark(scn));
        scn.PassAllResponses();
        assertEquals(before + 7, ability(scn, dark(scn)), 0);
        // one choice each turn
        assertFalse(offeredBefore(scn, LS, mask, "Ignore battle damage", () -> scn.GetCurrentPhase() == Phase.MOVE));
        assertEquals(before + 7, ability(scn, dark(scn)), 0);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(before, ability(scn, dark(scn)), 0);
    }

    // ---- 1108_27o Bantha Herd

    @Test
    public void BanthaHerdPrintedAddsTwoToForceDrainsWhereOnlyTuskensAndBanthasHaveAbility() {
        for (String id : List.of("1108_27o", "1108_27")) {
            var scn = game(cards(), cards("herd", id, "tusken", "1_196", "trooper", TROOPER, "farm", "1_292", "cantina", "1_290"));
            var farm = scn.GetDSCard("farm");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.AttachCardsTo(dark(scn), scn.GetDSCard("herd"));
            scn.MoveCardsToLocation(farm, scn.GetDSCard("tusken"));
            float printed = drainAmount(scn, dark(scn), DS);
            float withTusken = drainAmount(scn, farm, DS);
            scn.MoveCardsToLocation(farm, scn.GetDSCard("trooper"));
            float notOnly = drainAmount(scn, farm, DS);
            assertEquals(id, id.endsWith("o") ? 2 : 0, withTusken - notOnly, 0);
            assertEquals(printed, drainAmount(scn, dark(scn), DS), 0);
        }
    }

    // ---- 1108_29o Cane Adiss

    @Test
    public void CaneAdissPrintedAlsoTakesACardOnceEachTurnTheyRetrieveForce() {
        for (String id : List.of("1108_29o", "1108_29")) {
            var scn = game(cards("trooper", REBEL_TROOPER), cards("cane", id));
            scn.StartGame();
            scn.AttachCardsTo(dark(scn), scn.GetDSCard("cane"));
            for (int i = 1; i <= 3; i++) scn.MoveCardsToLSHand(scn.GetLSFiller(i));
            for (int i = 4; i <= 9; i++) scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
            scn.SkipToLSTurn(Phase.CONTROL);
            var source = light(scn);
            for (boolean first : List.of(true, false)) {
                int hand = scn.GetLSHandCount();
                scn.LSExecuteAdHocEffect(source, new RetrieveForceEffect(new TopLevelGameTextAction(source, LS, source.getCardId()), LS, 1));
                for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions(); i++) {
                    if (mayChoose(scn, LS, scn.GetLSFiller(1))) scn.LSChooseCard(scn.GetLSFiller(1));
                    else if (mayChoose(scn, LS, scn.GetLSFiller(2))) scn.LSChooseCard(scn.GetLSFiller(2));
                    else step(scn);
                }
                assertEquals(id + first, hand - (first && id.endsWith("o") ? 1 : 0), scn.GetLSHandCount());
                scn.DSPass();
            }
        }
    }

    // ---- 1108_36o Hutt Bounty

    @Test
    public void HuttBountyPrintedWorksAtJabbasSiteAndRelatedLocations() {
        var scn = game(cards("luke", LUKE), cards("bounty", "1108_36o", "jabba", "6_109", "farm", "1_292", "trooper", TROOPER));
        var bounty = scn.GetDSCard("bounty");
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetDSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("jabba"), luke);
        scn.MoveCardsToDSHand(bounty);
        ready(scn, DS, Phase.DEPLOY, 5);
        float generation = query(scn).getForceGenerationFromLocation(scn.gameState(), farm, DS);
        scn.DSDeployCard(bounty);
        chooseUntil(scn, DS, () -> bounty.getZone().isInPlay(), dark(scn));
        assertTrue(scn.IsAttachedTo(dark(scn), bounty));
        scn.PassAllResponses();
        assertEquals(generation + 1, query(scn).getForceGenerationFromLocation(scn.gameState(), farm, DS), 0);
        scn.LSPass();
        // outside battle, and Luke is a Jedi in training: any character with a gangster
        search(scn, DS, bounty, "power = 0", luke);
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(luke));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bounty));
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetPower(luke));
        scn.MoveCardsToLocation(light(scn), scn.GetDSCard("jabba"));
        assertEquals(generation, query(scn).getForceGenerationFromLocation(scn.gameState(), farm, DS), 0);
    }

    // ---- 1108_38o Jabba's Sail Barge

    @Test
    public void SailBargePrintedHelpsAliensAboardAndIsImmuneOnlyWithPassengerDeck() {
        for (String id : List.of("1108_38o", "1108_38")) {
            boolean old = id.endsWith("o");
            var scn = game(cards(), cards("barge", id, "greedo", "2_89", "trooper", TROOPER, "deck", "6_167", "jabba", "6_109"));
            var barge = scn.GetDSCard("barge");
            scn.StartGame();
            scn.MoveCardsToLocation(dark(scn), barge, scn.GetDSCard("jabba"));
            scn.MoveCardsToDSHand(scn.GetDSCard("greedo"), scn.GetDSCard("trooper"));
            for (String name : List.of("greedo", "trooper")) {
                var card = scn.GetDSCard(name);
                assertEquals(id + name, card.getBlueprint().getDeployCost() - (old && name.equals("greedo") ? 1 : 0), deployCost(scn, card, barge), 0);
            }
            scn.BoardAsPassenger(barge, scn.GetDSCard("trooper"));
            assertFalse(totallyImmune(scn, barge));
            if (old) {
                scn.MoveLocationToTable(scn.GetDSCard("deck"));
                assertTrue(totallyImmune(scn, barge));
            } else {
                scn.BoardAsPilot(barge, scn.GetDSCard("greedo"));
                assertEquals(6, immuneToAttritionLessThan(scn, barge), 0);
            }
        }
    }

    // ---- 1108_39o Jabba's Space Cruiser

    @Test
    public void SpaceCruiserPrintedCostsThreeAndCallsAnIndependentStarshipToABattle() {
        var scn = game(cards("xwing", "1_146"), cards("cruiser", "1108_39o", "slave", "5_177", "boba", "5_91", "jabba", "6_109", "pilot", "6_103", "tatooine", "1_289"));
        var cruiser = scn.GetDSCard("cruiser");
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(cruiser);
        ready(scn, DS, Phase.DEPLOY, 8);
        scn.MoveCardsToDSHand(scn.GetDSCard("jabba"));
        int force = scn.GetDSForcePileCount();
        assertEquals(3, deployCost(scn, cruiser, tatooine), 0);
        scn.MoveCardsToLocation(tatooine, cruiser, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(cruiser, scn.GetDSCard("pilot"));
        assertFalse(totallyImmune(scn, cruiser));
        scn.BoardAsPassenger(cruiser, scn.GetDSCard("jabba"));
        assertTrue(totallyImmune(scn, cruiser));
        scn.MoveCardsToDSHand(slave, boba);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.DrainDSForcePileTo(0);
        scn.LSUseCardAction(tatooine, "Initiate battle");
        assertTrue(offeredBefore(scn, DS, cruiser, "react", () -> scn.GetCurrentPhase() == Phase.MOVE));
        use(scn, DS, cruiser, "Deploy Independent starship as a react");
        chooseUntil(scn, DS, () -> scn.IsAboardAsPilot(slave, boba), slave, boba, tatooine);
        assertAtLocation(tatooine, slave);
    }

    // ---- 1108_40o J'Quille

    @Test
    public void JQuillePrintedDrawsABattleDestinyAndHelpsOtherWhiphids() {
        for (String id : List.of("1108_40o", "1108_40")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("luke", LUKE), cards("jquille", id, "whiphid", "6_110"));
            scn.StartGame();
            assertEquals(old ? 2 : 3, scn.GetDSCard("jquille").getBlueprint().getDeployCost(), 9);
            scn.MoveCardsToLocation(light(scn), scn.GetDSCard("jquille"), scn.GetLSCard("luke"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSStartBattleAndSkipToWeaponsSegment(light(scn));
            assertEquals(id, old ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void JQuillePrintedDrainsOnceWhenDeployed() {
        var scn = game(cards("luke", LUKE, "han", HAN), cards("jquille", "1108_40o"));
        scn.StartGame();
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        ready(scn, DS, Phase.DEPLOY, 5);
        int lost = scn.GetLSLostPileCount();
        scn.DSDeployCard(scn.GetDSCard("jquille"));
        chooseUntil(scn, DS, () -> scn.AwaitingLSForceLossPayment(), light(scn));
        payAll(scn);
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    // ---- 1108_44o Sacrifice

    @Test
    public void SacrificePrintedMayTargetAnEffectImmuneToAlter() {
        for (String id : List.of("1108_44o", "1108_44")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("luke", LUKE), cards("sacrifice", id, "order", "8_118", "vader", VADER));
            var order = scn.GetDSCard("order");
            scn.StartGame();
            assertTrue(order.getBlueprint().isImmuneToCardTitle(Title.Alter));
            scn.MoveCardsToDSSideOfTable(order);
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(2);
            scn.LSUseCardAction(light(scn), "Initiate battle");
            boolean offered = offeredBefore(scn, DS, scn.GetDSCard("sacrifice"), null, () -> scn.GetCurrentPhase() == Phase.MOVE);
            assertEquals(id, old, offered);
            if (!old) continue;
            int destiny = scn.GetDestiny(order);
            int force = scn.GetDSForcePileCount();
            scn.PrepareDSDestiny(0);
            scn.DSPlayCard(scn.GetDSCard("sacrifice"));
            chooseUntil(scn, DS, () -> scn.DSDecisionAvailable("Choose Force to activate"), order);
            scn.DSDecided(destiny);
            scn.PassAllResponses();
            assertTrue(scn.GetDSUsedPile().contains(order));
            assertEquals(force + destiny, scn.GetDSForcePileCount());
        }
    }

    // ---- 1108_47o URoRRuR'R'R's Bantha, 1108_48o Ur'Ru'r

    @Test
    public void BanthaPrintedDrainsForTwoMoreAndSpoilsOpponentsBattleDestinyWithItsMaster() {
        for (boolean master : List.of(true, false)) {
            var scn = game(cards("luke", LUKE, "obiwan", "1_21"), cards("trooper", TROOPER, "bantha", "1108_47o", "urorru", "1210_25", "farm", "1_292"));
            var bantha = scn.GetDSCard("bantha");
            var site = dark(scn);
            scn.StartGame();
            scn.MoveCardsToLocation(site, bantha);
            float drain = drainAmount(scn, site, DS);
            if (master) scn.BoardAsPassenger(bantha, scn.GetDSCard("urorru"));
            assertEquals(drain + (master ? 2 : 0), drainAmount(scn, site, DS), 0);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(2);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(5);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(master ? 2 : 5, scn.GetLSTotalDestiny());
        }
    }

    @Test
    public void UrRurPrintedMovesOrActivatesOncePerTurnInAnyPhase() {
        for (boolean move : List.of(true, false)) {
            var scn = game(cards(), cards("urrur", "1108_48o", "farm", "1_292"));
            var urrur = scn.GetDSCard("urrur");
            var farm = scn.GetDSCard("farm");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.MoveCardsToLocation(dark(scn), urrur);
            scn.SkipToDSTurn(Phase.CONTROL);
            int force = scn.GetDSForcePileCount();
            assertTrue(scn.DSCardActionAvailable(urrur, "Relocate to adjacent site"));
            if (move) search(scn, DS, urrur, "Relocate to adjacent site", farm);
            else use(scn, DS, urrur, "Activate 1 Force");
            scn.PassAllResponses();
            assertAtLocation(move ? farm : dark(scn), urrur);
            assertEquals(force + (move ? 0 : 1), scn.GetDSForcePileCount());
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(urrur, "Activate 1 Force"));
            assertFalse(scn.DSCardActionAvailable(urrur, "Relocate to adjacent site"));
        }
    }
}
