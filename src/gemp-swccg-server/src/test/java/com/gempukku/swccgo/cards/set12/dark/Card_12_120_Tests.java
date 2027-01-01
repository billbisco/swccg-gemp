package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beggar", "1_44");
                    put("frozen", "5_23");
                    put("luke", "1_19");
                    put("mirax", "10_12");
                }},
                new HashMap<>() {{
                    put("televan", "12_120");
                    put("reegesk", "2_102");
                    put("watto", "11_65");
                    put("labria", "1_184");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                    put("mosespa", "11_93");
                    put("moseisley", "1_295");
                    put("fett", "5_91");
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
    public void TelevanKoreyyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("televan").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    @Test
    public void TelevanKoreyyCancelsBeggarAndFrozenAssetsAlreadyOnTableWhenDeployed() {
        var scn = GetScenario();
        var beggar = scn.GetLSCard("beggar");
        var frozen = scn.GetLSCard("frozen");
        var televan = scn.GetDSCard("televan");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, beggar);
        scn.MoveCardsToLSSideOfTable(frozen);
        scn.MoveCardsToDSHand(televan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(televan);
        scn.DSChooseCard(site);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, beggar, frozen);
        assertAtLocation(site, televan);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void TelevanKoreyyCancelsBeggarAsItIsPlayed() {
        var scn = GetScenario();
        var beggar = scn.GetLSCard("beggar");
        var televan = scn.GetDSCard("televan");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), televan);
        scn.MoveCardsToLSHand(beggar);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(beggar);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, beggar);
    }

    @Test
    public void TelevanKoreyyCancelsFrozenAssetsAsItIsPlayed() {
        var scn = GetScenario();
        var frozen = scn.GetLSCard("frozen");
        var televan = scn.GetDSCard("televan");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), televan);
        scn.MoveCardsToLSHand(frozen);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(frozen);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, frozen);
    }

    @Test
    public void TelevanKoreyyAddsOneToPowerOfYourThievesGamblersAndInformationBrokersAtRelatedTatooineSites() {
        var scn = GetScenario();
        //test1: your thief, gambler and information broker at another Tatooine site
        //test2: your other character and opponent's information broker there are unchanged
        //test3: Televan's own site is not a related site
        //test4: a site on another planet is not a related Tatooine site
        var mirax = scn.GetLSCard("mirax");
        var televan = scn.GetDSCard("televan");
        var reegesk = scn.GetDSCard("reegesk");
        var watto = scn.GetDSCard("watto");
        var labria = scn.GetDSCard("labria");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        scn.MoveLocationToTable(mosespa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), reegesk, watto, labria, trooper, mirax);
        scn.SkipToDSTurn(Phase.CONTROL);
        int thief = scn.GetPower(reegesk);
        int gambler = scn.GetPower(watto);
        int broker = scn.GetPower(labria);

        scn.MoveCardsToLocation(mosespa, televan);
        assertEquals(thief + 1, scn.GetPower(reegesk)); //test1
        assertEquals(gambler + 1, scn.GetPower(watto));
        assertEquals(broker + 1, scn.GetPower(labria));
        assertEquals(1, scn.GetPower(trooper)); //test2
        assertEquals(2, scn.GetPower(mirax));
        assertEquals(2, scn.GetPower(televan));

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), televan);
        assertEquals(thief, scn.GetPower(reegesk)); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), televan);
        assertEquals(thief, scn.GetPower(reegesk)); //test4
    }

    @Test
    public void TelevanKoreyyMayDrawOneBattleDestinyAtMarketplaceCantinaAndMosEspa() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var televan = scn.GetDSCard("televan");
        var cantina = scn.GetDSCard("cantina");
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(mosespa);
        for (var site : java.util.List.of(marketplace, cantina, mosespa)) {
            scn.MoveCardsToLocation(site, televan, luke);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(1, scn.GetDSBattleDestinyCount());
            scn.MoveCardsToDSHand(televan);
            scn.SkipToLSTurn();
        }
    }

    @Test
    public void TelevanKoreyyMayNotDrawBattleDestinyAtOtherTatooineSites() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var televan = scn.GetDSCard("televan");
        var moseisley = scn.GetDSCard("moseisley");

        scn.StartGame();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(moseisley, televan, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(moseisley);

        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void TelevanKoreyyDoesNotAddToBattleDestinyYouCanAlreadyDraw() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var televan = scn.GetDSCard("televan");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, televan, fett, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);

        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
