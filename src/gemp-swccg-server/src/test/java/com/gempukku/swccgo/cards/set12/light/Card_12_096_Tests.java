package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "12_96");
                    put("panaka", "12_2");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dengar", "4_100");
                    put("atst", "8_172");
                    put("mynock", "4_110");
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
    public void PanakasBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blaster").getBlueprint();

        assertEquals("Panaka's Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private void Fire(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var blaster = scn.GetLSCard("blaster");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");
        var atst = scn.GetDSCard("atst");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), panaka, luke, dengar, atst);
        scn.AttachCardsTo(panaka, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(dengar, atst));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void PanakasBlasterDeploysOnlyOnPanakaForFree() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, panaka);
        scn.MoveCardsToLSHand(blaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(blaster);
        assertTrue(scn.LSHasCardChoiceAvailable(panaka));
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(panaka);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(panaka, blaster));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void PanakasBlasterHitsWhenDestinyPlusTwoIsMoreThanDefenseValueAndAddsThreeToYourTotalPower() {
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");

        Fire(scn, dengar, 1);
        assertTrue(dengar.isHit());
        scn.LSChooseAction("Add 3 to total power");
        scn.PassAllResponses();
        assertEquals(10, scn.GetLSTotalPower());
    }

    @Test
    public void PanakasBlasterMissesWhenDestinyPlusTwoEqualsDefenseValueAndAddsNoPower() {
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");

        Fire(scn, dengar, 0);
        assertFalse(dengar.isHit());
        assertEquals(7, scn.GetLSTotalPower());
    }

    @Test
    public void PanakasBlasterAddsThreeToTotalPowerWhenItHitsVehicle() {
        var scn = GetScenario();
        var atst = scn.GetDSCard("atst");

        Fire(scn, atst, 3);
        assertTrue(atst.isHit());
        assertEquals(10, scn.GetLSTotalPower());
    }

    @Test
    public void PanakasBlasterMayTargetCreature() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var panaka = scn.GetLSCard("panaka");
        var mynock = scn.GetDSCard("mynock");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), panaka, mynock);
        scn.AttachCardsTo(panaka, blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSStartingLocation(), "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(mynock);
        scn.PassAllResponses();
        assertTrue(mynock.isHit());
    }
}
