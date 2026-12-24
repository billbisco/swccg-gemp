package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("momaw", "1_20");
                    put("elom", "6_12");
                    put("operative", "7_2");
                    put("ewok", "8_13");
                    put("rebel", "1_28");
                    put("arcona", "2_1");
                }},
                new HashMap<>() {{
                    put("tyranny", "8_147");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("rifle", "1_312");
                    put("greedo", "2_89");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ImperialTyrannyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tyranny").getBlueprint();

        assertEquals("Imperial Tyranny", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String ADD_ONE = "Add one battle destiny";
    private static final String ADD_THREE = "add 3 to total power";
    private static final String WEAPON = "Add 2 to total weapon destiny";

    private VirtualTableScenario battle(String darkCharacter, String lightCharacter, boolean darkInitiates) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("tyranny"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(darkCharacter), scn.GetLSCard(lightCharacter));
        if (darkInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void ImperialTyrannyAddsOneBattleDestinyWhenOpponentsAlienDefendsAgainstNonUniqueImperial() {
        var scn = battle("trooper", "momaw", true);
        assertEquals(0, scn.GetDSBattleDestinyCount());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tyranny"), ADD_THREE));
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("tyranny"), ADD_ONE);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(1, scn.GetDSTotalPower());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tyranny"));
    }

    @Test
    public void ImperialTyrannyAlsoAddsThreePowerAgainstEwokElomOrOperative() {
        for (var alien : new String[]{"ewok", "elom", "operative"}) {
            var scn = battle("trooper", alien, true);
            scn.DSPlayCardAndPassResponses(scn.GetDSCard("tyranny"), ADD_THREE);
            assertEquals(1, scn.GetDSBattleDestinyCount());
            assertEquals(4, scn.GetDSTotalPower());
        }
    }

    @Test
    public void ImperialTyrannyNeedsDefendingAlienAndNonUniqueImperial() {
        var notDefending = battle("trooper", "momaw", false);
        assertFalse(notDefending.DSCardPlayAvailable(notDefending.GetDSCard("tyranny")));
        var notAlien = battle("trooper", "rebel", true);
        assertFalse(notAlien.DSCardPlayAvailable(notAlien.GetDSCard("tyranny")));
        var uniqueImperial = battle("vader", "momaw", true);
        assertFalse(uniqueImperial.DSCardPlayAvailable(uniqueImperial.GetDSCard("tyranny")));
        var notImperial = battle("greedo", "momaw", true);
        assertFalse(notImperial.DSCardPlayAvailable(notImperial.GetDSCard("tyranny")));
    }

    private VirtualTableScenario troopersRifleTargets(String target, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("tyranny"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 6 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.GetCurrentDecision().getText().contains("Fire")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void ImperialTyrannyAddsTwoToTotalWeaponDestinyWhenTargetingNonUniqueAlien() {
        var scn = troopersRifleTargets("arcona", 0);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("tyranny"), WEAPON);
        assertTrue(scn.GetLSCard("arcona").isHit());

        var without = troopersRifleTargets("arcona", 0);
        without.PassAllResponses();
        assertFalse(without.GetLSCard("arcona").isHit());
    }

    @Test
    public void ImperialTyrannyMayNotAddToWeaponDestinyWhenTargetingUniqueAlien() {
        var scn = troopersRifleTargets("momaw", 0);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tyranny"), WEAPON));
    }
}
