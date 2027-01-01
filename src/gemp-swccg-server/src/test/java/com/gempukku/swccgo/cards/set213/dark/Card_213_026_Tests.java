package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** First Light: Dryden's Study */
public class Card_213_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("card", "213_26"); // First Light: Dryden's Study
                    put("light", "221_19"); // First Light
                    put("coruscant", "7_275"); // Coruscant
                    put("vos", "213_4"); // Dryden Vos
                    put("qira", "217_19"); // Qi'ra, Top Lieutenant
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FirstLightDrydensStudyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("First Light: Dryden's Study", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_13);
            add(Icon.INTERIOR_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The First Light is at Coruscant with this site on table. */
    private VirtualTableScenario GetStudy() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveCardsToLocation(scn.GetDSCard("coruscant"), scn.GetDSCard("light"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void FirstLightDrydensStudyMovesCrimsonDawnLeaderBetweenHereAndAnotherSite() {
        var scn = GetStudy();
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vos"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(2);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Move from here to another site");
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetDSCard("vos"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vos"));
    }

    @Test
    public void FirstLightDrydensStudyReducesLightSideForceDrainHereUnlessVosOnTable() {
        var scn = GetStudy();
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vos"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), VirtualTableScenario.epsilon);
    }
}
