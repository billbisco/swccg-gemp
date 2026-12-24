package com.gempukku.swccgo.cards.set1230.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("paploo", "8_24");
                    put("catapult", "8_88");
                    put("rebel", "1_28");
                    put("forest", "8_72");
                    put("leia", "1_17");
                    put("chirpa", "1230_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("djas", "1_171");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void ChiefChirpaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chirpa").getBlueprint();
        assertEquals("Chief Chirpa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ChiefChirpaDeploysOnlyOnEndor() {
        var scn = GetScenario();
        var chirpa = scn.GetLSCard("chirpa");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLSHand(chirpa);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(chirpa);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        assertAtLocation(forest, chirpa);
    }

    @Test
    public void ChiefChirpaAddsOneToPowerOfEwoksOnEndorOnly() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var chirpa = scn.GetLSCard("chirpa");
        var paploo = scn.GetLSCard("paploo");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, paploo, scn.GetLSCard("rebel"));
        int before = scn.GetPower(paploo);
        scn.MoveCardsToLocation(forest, chirpa);
        assertEquals(before + 1, scn.GetPower(paploo));
        assertEquals(1, scn.GetPower(chirpa));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), paploo);
        assertEquals(0, scn.GetPower(paploo));
    }

    /** Battle at Endor: Dense Forest; the Ewok Catapult (with one Ewok present, so +1) fires at Djas Puhr, defense value 4. */
    private VirtualTableScenario fireCatapult(boolean withChirpa, int destiny) {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var catapult = scn.GetLSCard("catapult");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard(withChirpa ? "chirpa" : "paploo"), scn.GetLSCard("rebel"),
                scn.GetLSCard("leia"), catapult, scn.GetDSCard("vader"), scn.GetDSCard("djas"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(forest);
        scn.PassAllResponsesUntil("weapons segment");
        while (!scn.AwaitingLSWeaponsSegmentActions()) {
            scn.DSPass();
        }
        if (withChirpa) {
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(catapult, "Fire");
        }
        return scn;
    }

    @Test
    public void ChiefChirpaLetsEwokCatapultMakeANonDarkJediCharacterLost() {
        var scn = fireCatapult(true, 4);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("djas"), scn.GetDSCard("trooper")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetDSCard("djas"));
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("djas"));
        assertAtLocation(scn.GetLSCard("forest"), scn.GetDSCard("trooper"));
    }

    @Test
    public void ChiefChirpaEwokCatapultMissesWhenTotalEqualsDefenseValue() {
        var scn = fireCatapult(true, 3);
        scn.LSChooseCard(scn.GetDSCard("djas"));
        scn.PassAllResponsesUntil("");
        assertAtLocation(scn.GetLSCard("forest"), scn.GetDSCard("djas"));
    }

    @Test
    public void ChiefChirpaIsNeededForEwokCatapultToTargetCharacters() {
        var scn = fireCatapult(false, 0);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("catapult")));
    }

    @Test
    public void ChiefChirpaMayNotBeTargetedByWeapons() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("chirpa"), scn.GetLSCard("rebel"), scn.GetLSCard("leia"),
                scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), blaster);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSInitiateBattle(forest);
        scn.PassAllResponsesUntil("weapons segment");
        while (!scn.AwaitingDSWeaponsSegmentActions()) {
            scn.LSPass();
        }
        scn.DSUseCardAction(blaster, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("rebel"), scn.GetLSCard("leia")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("chirpa")));
    }
}
