package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wioslea", "1_33");
                    put("luke", "1_19");
                    put("pistol", "1_152");
                    put("bolt", "1_38");
                    put("r2", "2_14");
                }},
                new HashMap<>() {{
                    put("guri", "10_41");
                    put("xizor", "10_45");
                    put("vader", "1_168");
                    put("cruiser", "1_302");
                    put("fourLom", "4_91");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("6_87"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GuriStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("guri").getBlueprint();

        assertEquals("Guri", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.BLACK_SUN_AGENT);
            add(Keyword.BODYGUARD);
            add(Keyword.ASSASSIN);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASSASSIN);
        }});
    }

    @Test
    public void GuriAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var guri = scn.GetDSCard("guri");
        var cruiser = scn.GetDSCard("cruiser");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, cruiser);
        float power = scn.GetPower(cruiser);
        scn.BoardAsPilot(cruiser, guri);
        assertEquals(power + 2, scn.GetPower(cruiser), scn.epsilon);
    }

    @Test
    public void GuriProtectsXizorFromWeaponsWhilePresentWithHim() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var pistol = scn.GetLSCard("pistol");
        var guri = scn.GetDSCard("guri");
        var xizor = scn.GetDSCard("xizor");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, guri, xizor, vader, luke);
        scn.AttachCardsTo(luke, pistol);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.LSUseCardAction(pistol);
        assertTrue(scn.LSHasCardChoicesAvailable(guri, vader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(xizor));
    }

    @Test
    public void GuriLimitsOpponentToOneBattleDestinyUnlessVaderHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var guri = scn.GetDSCard("guri");
        var xizor = scn.GetDSCard("xizor");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, guri, xizor, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void GuriDoesNotLimitBattleDestinyWithVaderHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var guri = scn.GetDSCard("guri");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, guri, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.GetLSBattleDestinyLimit() > 1);
    }

    @Test
    public void GuriMayNotBePurchased() {
        var scn = GetScenario();
        var wioslea = scn.GetLSCard("wioslea");
        var guri = scn.GetDSCard("guri");
        var vader = scn.GetDSCard("vader");
        var fourLom = scn.GetDSCard("fourLom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, guri, vader, wioslea);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wioslea));
        scn.MoveCardsToLocation(dsSite, fourLom);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        assertTrue(scn.LSCardActionAvailable(wioslea));
    }

    @Test
    public void GuriIsImmuneToRestrainingBoltAndAttritionLessThanFive() {
        var scn = GetScenario();
        var bolt = scn.GetLSCard("bolt");
        var r2 = scn.GetLSCard("r2");
        var guri = scn.GetDSCard("guri");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, guri, r2);
        scn.MoveCardsToLSHand(bolt);
        var querying = scn.game().getModifiersQuerying();
        assertEquals(5, querying.getImmunityToAttritionLessThan(scn.gameState(), guri), scn.epsilon);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(bolt);
        assertTrue(scn.LSHasCardChoiceNotAvailable(guri));
    }
}
