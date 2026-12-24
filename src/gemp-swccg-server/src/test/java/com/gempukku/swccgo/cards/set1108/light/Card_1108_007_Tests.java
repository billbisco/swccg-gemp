package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("madak", "1108_7");
                    put("talz", "1_31");
                    put("wolfman", "1_30");
                    put("arcona", "2_1");
                    put("saurin", "2_20");
                    put("momaw", "1_20");
                    put("momaw2", "1_20");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("hunter", "6_131");
                    put("vader", "1_168");
                    put("djas", "1_171");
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
    public void EllorrsMadakStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("madak").getBlueprint();
        assertEquals(Title.Ellorrs_Madak, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void EllorrsMadakDeploysOnTable() {
        var scn = GetScenario();
        var madak = scn.GetLSCard("madak");

        scn.StartGame();
        scn.MoveCardsToLSHand(madak);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(madak));
        scn.LSPlayCard(madak);
        scn.PassAllResponses();
        assertInZone(com.gempukku.swccgo.common.Zone.SIDE_OF_TABLE, madak);
    }

    private VirtualTableScenario withMadak() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("madak"));
        return scn;
    }

    @Test
    public void EllorrsMadakYourRestrictedAliensDeployForOneLess() {
        var scn = withMadak();
        scn.MoveCardsToLSHand(scn.GetLSCard("talz"), scn.GetLSCard("momaw"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hunter"));
        assertEquals(0, scn.GetDeployCost(scn.GetLSCard("talz")));
        //test1: a unique alien
        assertEquals(2, scn.GetDeployCost(scn.GetLSCard("momaw")));
        //test2: opponent's three-dot alien
        var hunter = scn.GetDSCard("hunter");
        assertEquals(hunter.getBlueprint().getDeployCost(), scn.GetDeployCost(hunter), scn.epsilon);
    }

    @Test
    public void EllorrsMadakYourRepIsImmuneToAttritionAndMayNotBeCaptured() {
        var scn = GetScenario();
        var rep = scn.GetLSCard("momaw");
        var other = scn.GetLSCard("talz");
        var hunter = scn.GetDSCard("hunter");
        scn.StartGame();
        scn.gameState().setRep(scn.LS, scn.GetLSCard("momaw2"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("madak"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rep, other, hunter);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rep), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), other), scn.epsilon);
        var querying = scn.game().getModifiersQuerying();
        assertFalse(querying.canBeTargetedBy(scn.gameState(), rep, hunter, Collections.singleton(TargetingReason.TO_BE_CAPTURED)));
        assertTrue(querying.canBeTargetedBy(scn.gameState(), other, hunter, Collections.singleton(TargetingReason.TO_BE_CAPTURED)));
    }

    /** Battle at your site with aliens of four or five species there; each side draws one destiny. */
    private VirtualTableScenario battleWithSpecies(boolean five) {
        var scn = withMadak();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("talz"), scn.GetLSCard("wolfman"), scn.GetLSCard("arcona"), scn.GetLSCard("momaw"), scn.GetDSCard("djas"));
        if (five) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("saurin"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(5);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void EllorrsMadakFiveSpeciesRaiseYourAndLowerOpponentsBattleDestinyDraws() {
        var scn = battleWithSpecies(true);
        assertEquals(5, scn.GetLSTotalDestiny());
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void EllorrsMadakFourSpeciesChangeNoBattleDestiny() {
        var scn = battleWithSpecies(false);
        assertEquals(3, scn.GetLSTotalDestiny());
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    private int forceDrain(boolean dark, boolean five) {
        var scn = withMadak();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("talz"), scn.GetLSCard("wolfman"), scn.GetLSCard("arcona"), scn.GetLSCard("momaw"));
        if (five) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("saurin"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        if (dark) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetLSStartingLocation());
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(scn.GetDSStartingLocation());
        }
        scn.PassAllResponsesUntil("Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EllorrsMadakFiveSpeciesRaiseOnlyYourForceDrains() {
        assertEquals(3, forceDrain(false, true));
        assertEquals(1, forceDrain(false, false));
        assertEquals(1, forceDrain(true, true));
    }
}
