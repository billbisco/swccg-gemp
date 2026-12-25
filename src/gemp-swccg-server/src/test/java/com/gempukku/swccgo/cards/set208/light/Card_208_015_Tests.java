package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jakku", "208_15");
                    put("lor", "204_7");
                    put("finn", "204_6");
                    put("poe", "204_8");
                    put("rey", "204_9");
                    put("village", "204_31");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void WhyDoesEveryoneWantToGoBackToJakkuStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jakku").getBlueprint();

        assertEquals("Why Does Everyone Want To Go Back To Jakku?!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WhyDoesEveryoneWantToGoBackToJakkuDeploysLorSanTekkaFromReserveDeck() {
        var scn = GetScenario();
        var jakku = scn.GetLSCard("jakku");
        var lor = scn.GetLSCard("lor");
        var village = scn.GetLSCard("village");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(jakku);
        scn.MoveLocationToTable(village);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(lor);
        scn.LSUseCardAction(jakku, "Deploy Lor San Tekka");
        scn.PassAllResponses();
        scn.LSChooseCard(lor);
        scn.PassAllResponses();
        scn.LSChooseCard(village);
        scn.PassAllResponses();
        assertAtLocation(village, lor);
    }

    /** Finn, a Resistance character of ability 3, is forfeited from a battle at the given site. */
    private VirtualTableScenario LoseFinn(boolean atJakkuSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("jakku"));
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        var site = atJakkuSite ? scn.GetLSCard("village") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("finn"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("poe"), scn.GetLSCard("rey"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("finn"));
        return scn;
    }

    @Test
    public void WhyDoesEveryoneWantToGoBackToJakkuTakesAResistanceCharacterOfLesserAbilityWhenOneIsLostFromAJakkuSite() {
        var scn = LoseFinn(true);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("jakku"), "Take character of ability < 3");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("poe"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("poe"));
    }

    @Test
    public void WhyDoesEveryoneWantToGoBackToJakkuDoesNothingWhenOneIsLostElsewhere() {
        var scn = LoseFinn(false);
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("jakku")));
    }
}
