package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("nikto", "6_115");
                    put("chamber", "6_162");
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
    public void NiktoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nikto").getBlueprint();

        assertEquals("Nikto", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NIKTO, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NiktoDeploysOnlyToJabbasPalaceSite() {
        var scn = GetScenario();
        var nikto = scn.GetDSCard("nikto");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(nikto);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(nikto);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, nikto);
    }

    @Test
    public void NiktoHasPowerAndForfeitPlusTwoWhenDefendingBattleAtJabbasPalaceSite() {
        var scn = GetScenario();
        //test1: not before the battle
        //test2: +2 while defending
        var luke = scn.GetLSCard("luke");
        var nikto = scn.GetDSCard("nikto");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, nikto, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertEquals(2, scn.GetPower(nikto)); //test1
        assertEquals(3, scn.GetForfeit(nikto));
        scn.LSInitiateBattle(chamber);
        assertEquals(4, scn.GetPower(nikto)); //test2
        assertEquals(5, scn.GetForfeit(nikto));
    }

    @Test
    public void NiktoHasNoBonusWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var nikto = scn.GetDSCard("nikto");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, nikto, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        assertEquals(2, scn.GetPower(nikto));
        assertEquals(3, scn.GetForfeit(nikto));
    }

    @Test
    public void NiktoHasNoBonusWhenDefendingElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var nikto = scn.GetDSCard("nikto");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, nikto, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        assertEquals(2, scn.GetPower(nikto));
        assertEquals(3, scn.GetForfeit(nikto));
    }
}
