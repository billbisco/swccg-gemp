package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("base", "8_124");
                    put("endor", "8_157");
                    put("dark", "8_161");
                    put("clearing", "8_164");
                    put("ancient", "8_158");
                    put("bunker", "8_160");
                    put("biker1", "8_92");
                    put("biker2", "8_92");
                    put("biker3", "8_92");
                    put("biker4", "8_92");
                    put("atst", "8_171");
                    put("empty", "8_172");
                    put("isd", "1_302");
                    put("trooper", "1_194");
                    put("pack", "1_219");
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
    public void EstablishSecretBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("base").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** The Endor system and three of its sites. */
    private void EndorSites(VirtualTableScenario scn) {
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(clearing);
        scn.MoveLocationToTable(ancient);
    }

    private boolean MayDeploy(VirtualTableScenario scn) {
        var base = scn.GetDSCard("base");
        scn.MoveCardsToDSHand(base);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSDeployAvailable(base);
    }

    @Test
    public void EstablishSecretBaseDeploysFreeOnEndorSystemWhenBikerScoutsAndAtStsControlThreeEndorSites() {
        var scn = GetScenario();
        //test1: two biker scouts and a piloted AT-ST
        var base = scn.GetDSCard("base");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var atst = scn.GetDSCard("atst");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveCardsToLocation(dark, biker1);
        scn.MoveCardsToLocation(clearing, biker2);
        scn.MoveCardsToLocation(ancient, atst);
        assertTrue(MayDeploy(scn)); //test1
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(base);
        scn.DSChooseCard(endor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(endor, base));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void EstablishSecretBaseCannotDeployWithOtherCharacterControllingTheThirdSite() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveCardsToLocation(dark, biker1);
        scn.MoveCardsToLocation(clearing, biker2);
        scn.MoveCardsToLocation(ancient, trooper);
        assertFalse(MayDeploy(scn));
    }

    @Test
    public void EstablishSecretBaseCannotDeployIfOpponentIsAtOneOfTheSites() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var atst = scn.GetDSCard("atst");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveCardsToLocation(dark, biker1);
        scn.MoveCardsToLocation(clearing, biker2);
        scn.MoveCardsToLocation(ancient, atst, luke);
        assertFalse(MayDeploy(scn));
    }

    /** Dark Side drains at Endor with the Effect there for this total. */
    private void DSDrainsEndor(VirtualTableScenario scn, int total) {
        var base = scn.GetDSCard("base");
        var endor = scn.GetDSCard("endor");
        var isd = scn.GetDSCard("isd");
        scn.AttachCardsTo(endor, base);
        scn.MoveCardsToLocation(endor, isd);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(endor);
        scn.PassForceDrainStartResponses();
        assertEquals(total, scn.GetForceDrainTotal());
    }

    @Test
    public void EstablishSecretBaseAddsOneToYourForceDrainForEachEndorSiteYourBikerScoutOrAtStControls() {
        var scn = GetScenario();
        //test1: 2 + 2; an unpiloted AT-ST and a stormtrooper do not count
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var bunker = scn.GetDSCard("bunker");
        var biker1 = scn.GetDSCard("biker1");
        var atst = scn.GetDSCard("atst");
        var empty = scn.GetDSCard("empty");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(dark, biker1);
        scn.MoveCardsToLocation(clearing, atst);
        scn.MoveCardsToLocation(ancient, trooper);
        scn.MoveCardsToLocation(bunker, empty);
        DSDrainsEndor(scn, 4); //test1
    }

    @Test
    public void EstablishSecretBaseAddsNoMoreThanThreeToYourForceDrain() {
        var scn = GetScenario();
        //test1: four sites, 2 + 3
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var bunker = scn.GetDSCard("bunker");
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var biker3 = scn.GetDSCard("biker3");
        var biker4 = scn.GetDSCard("biker4");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(dark, biker1);
        scn.MoveCardsToLocation(clearing, biker2);
        scn.MoveCardsToLocation(ancient, biker3);
        scn.MoveCardsToLocation(bunker, biker4);
        DSDrainsEndor(scn, 5); //test1
    }

    @Test
    public void EstablishSecretBaseAddsNothingWithoutBikerScoutsOrAtSts() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        EndorSites(scn);
        scn.MoveCardsToLocation(dark, trooper);
        DSDrainsEndor(scn, 2);
    }

    @Test
    public void EstablishSecretBaseIsPlacedInUsedPileIfOpponentControlsEndorSystem() {
        var scn = GetScenario();
        //test1: not while both are there
        var xwing = scn.GetLSCard("xwing");
        var base = scn.GetDSCard("base");
        var endor = scn.GetDSCard("endor");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        EndorSites(scn);
        scn.AttachCardsTo(endor, base);
        scn.MoveCardsToLocation(endor, xwing, isd);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(endor, base)); //test1
        scn.MoveCardsToDSHand(isd);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, base);
    }

    @Test
    public void EstablishSecretBaseIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack may be targeted, this may not
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var base = scn.GetDSCard("base");
        var endor = scn.GetDSCard("endor");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, base);
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(pack)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(base));
    }
}
