package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** B-wing Bomber */
public class Card_9_066_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_66");
                    put("ion", "2_81");
                    put("ion2", "2_81");
                    put("madine", "9_21");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("devastator", "1_301");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BWingBomberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("B-wing Bomber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.B_WING);
        }});
    }

    @Test
    public void BWingBomberPermanentPilotIsSuspendedWhilePilotAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetLSCard("yavin")));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("madine"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("yavin")));
    }

    @Test
    public void BWingBomberMayFireTwoWeaponsInBattleAndAddsThreeToIonCannonDestiny() {
        //both SW-4 Ion Cannons fire; destiny 1 + 3 exceeds the TIE's defense value of 3, destiny 0 + 3 does not
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"), scn.GetDSCard("tie"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("ion"), scn.GetLSCard("ion2"));
        scn.EnsureLSForcePile(4);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("ion"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("tie")));
        scn.DSPass();
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("ion2"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetManeuver(scn.GetDSCard("tie")));
    }
}
