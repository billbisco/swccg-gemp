package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("pellaeon", "10_33");
                    put("thrawn", "10_40");
                    put("chimaera", "9_154");
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("tie", "4_172");
                    put("veers", "3_87");
                    put("labria", "1_184");
                    put("tarkin", "1_179");
                    put("kessel", "1_288");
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
    public void CaptainGiladPellaeonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pellaeon").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
    }

    @Test
    public void CaptainGiladPellaeonDeploysFreeToThrawnsLocationOnly() {
        var scn = GetScenario();
        var pellaeon = scn.GetDSCard("pellaeon");
        var thrawn = scn.GetDSCard("thrawn");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var other = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, thrawn);
        scn.MoveCardsToLocation(other, scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(pellaeon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(pellaeon, site);
        assertAtLocation(site, pellaeon);
        assertEquals(force, scn.GetDSForcePileCount());

        scn.MoveCardsToDSHand(pellaeon);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(pellaeon, other);
        assertAtLocation(other, pellaeon);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void CaptainGiladPellaeonAddsTwoToForfeitOfEachOtherImperialAboardSameCapitalStarship() {
        var scn = GetScenario();
        //test1: other Imperials aboard his capital starship
        //test2: not himself, not an alien aboard, not an Imperial aboard another starship
        var pellaeon = scn.GetDSCard("pellaeon");
        var veers = scn.GetDSCard("veers");
        var labria = scn.GetDSCard("labria");
        var tarkin = scn.GetDSCard("tarkin");
        var chimaera = scn.GetDSCard("chimaera");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, chimaera, destroyer);
        scn.MoveCardsToDSHand(pellaeon, veers, labria, tarkin);
        int veersForfeit = scn.GetForfeit(veers);
        int labriaForfeit = scn.GetForfeit(labria);
        int tarkinForfeit = scn.GetForfeit(tarkin);
        scn.BoardAsPassenger(chimaera, pellaeon, veers, labria);
        scn.BoardAsPassenger(destroyer, tarkin);

        assertEquals(veersForfeit + 2, scn.GetForfeit(veers)); //test1
        assertEquals(5, scn.GetForfeit(pellaeon)); //test2
        assertEquals(labriaForfeit, scn.GetForfeit(labria));
        assertEquals(tarkinForfeit, scn.GetForfeit(tarkin));
    }

    @Test
    public void CaptainGiladPellaeonAddsPowerToCapitalStarshipHePilots() {
        var scn = GetScenario();
        //test1: 2 to any capital starship
        //test2: 3 to Chimaera
        //test3: nothing to a starfighter, nor as a passenger
        var pellaeon = scn.GetDSCard("pellaeon");
        var chimaera = scn.GetDSCard("chimaera");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, chimaera, destroyer, tie);
        int chimaeraPower = scn.GetPower(chimaera);
        int destroyerPower = scn.GetPower(destroyer);
        scn.MoveCardsToDSHand(pellaeon);
        scn.BoardAsPilot(destroyer, pellaeon);
        assertEquals(destroyerPower + 2, scn.GetPower(destroyer)); //test1
        scn.MoveCardsToDSHand(pellaeon);
        scn.BoardAsPilot(chimaera, pellaeon);
        assertEquals(chimaeraPower + 3, scn.GetPower(chimaera)); //test2
        scn.MoveCardsToDSHand(pellaeon);
        scn.BoardAsPassenger(chimaera, pellaeon);
        assertEquals(chimaeraPower, scn.GetPower(chimaera)); //test3
        scn.MoveCardsToDSHand(pellaeon);
        scn.BoardAsPilot(tie, pellaeon);
        assertEquals(2, scn.GetPower(tie)); //test3
    }

    @Test
    public void CaptainGiladPellaeonAddsTwoToArmorAndHyperspeedOfChimaeraWithThrawnAboard() {
        var scn = GetScenario();
        //test1: both aboard
        //test2: Pellaeon alone aboard
        //test3: with Thrawn aboard another starship only
        var pellaeon = scn.GetDSCard("pellaeon");
        var thrawn = scn.GetDSCard("thrawn");
        var chimaera = scn.GetDSCard("chimaera");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(dantooine, chimaera);
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.MoveCardsToDSHand(pellaeon, thrawn);
        scn.BoardAsPassenger(chimaera, pellaeon);
        assertEquals(6, scn.GetArmor(chimaera)); //test2
        assertEquals(3, scn.GetHyperspeed(chimaera));
        scn.BoardAsPassenger(destroyer, thrawn);
        assertEquals(6, scn.GetArmor(chimaera)); //test3
        scn.MoveCardsToDSHand(thrawn);
        scn.BoardAsPassenger(chimaera, thrawn);
        assertEquals(8, scn.GetArmor(chimaera)); //test1
        assertEquals(5, scn.GetHyperspeed(chimaera));
    }
}
