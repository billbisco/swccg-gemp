package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("seeker", "1_161");
                    put("dune", "1_130");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("myo", "1_189");
                    put("bane", "6_95");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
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
    public void TarkinSeekerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("seeker").getBlueprint();

        assertEquals("Tarkin Seeker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
    }

    @Test
    public void TarkinSeekerDeploysForOneForceToUnoccupiedSite() {
        var scn = GetScenario();
        //test1: not where a player has presence
        var seeker = scn.GetLSCard("seeker");
        var dune = scn.GetLSCard("dune");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLSHand(seeker);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(seeker);
        assertTrue(scn.LSHasCardChoiceAvailable(dune));
        assertFalse(scn.LSHasCardChoiceAvailable(dsLocation)); //test1
        scn.LSChooseCard(dune);
        scn.PassAllResponses();
        assertAtLocation(dune, seeker);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void TarkinSeekerMakesAlienWithAbilityLessThanThreeAndItselfLost() {
        var scn = GetScenario();
        //test1: nothing happens with an alien of ability 4, a Rebel or Tarkin of ability 3 and more
        //test2: an alien of ability 1 or 2 is lost with the Seeker
        var seeker = scn.GetLSCard("seeker");
        var luke = scn.GetLSCard("luke");
        var myo = scn.GetDSCard("myo");
        var bane = scn.GetDSCard("bane");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, seeker);
        scn.MoveCardsToLocation(dsLocation, bane, tarkin, luke);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(dsLocation, bane, tarkin, luke, seeker); //test1
        scn.MoveCardsToLocation(dsLocation, myo);
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.DSChooseCard(myo); // the order in which the two are lost
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, myo, seeker); //test2
        assertAtLocation(dsLocation, bane, tarkin, luke);
    }
}
