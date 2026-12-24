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

public class Card_12_095_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "12_95");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("artoo", "2_1");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("dengar", "4_100");
                    put("atst", "8_172");
                    put("mynock", "4_110");
                    put("stormtrooper", "1_194");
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
    public void NabooSecurityOfficerBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blaster").getBlueprint();

        assertEquals("Naboo Security Officer Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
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

    private void FireAtDengar(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        var blaster = scn.GetLSCard("blaster");
        var dengar = scn.GetDSCard("dengar");
        var atst = scn.GetDSCard("atst");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shooter, dengar, atst);
        scn.AttachCardsTo(shooter, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(dengar, atst));
        assertTrue(scn.LSHasCardChoiceNotAvailable(shooter));
        scn.LSChooseCard(dengar);
        scn.PassAllResponses();
    }

    @Test
    public void NabooSecurityOfficerBlasterDeploysOnYourWarriorForOneForce() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var artoo = scn.GetLSCard("artoo");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, artoo, stormtrooper);
        scn.MoveCardsToLSHand(blaster);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(blaster);
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertTrue(scn.LSHasCardChoicesNotAvailable(artoo, stormtrooper));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, blaster));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void NabooSecurityOfficerBlasterHitsForFreeWhenDestinyIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");

        FireAtDengar(scn, luke, 3);
        assertTrue(dengar.isHit());
    }

    @Test
    public void NabooSecurityOfficerBlasterMissesWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");

        FireAtDengar(scn, luke, 2);
        assertFalse(dengar.isHit());
    }

    @Test
    public void NabooSecurityOfficerBlasterAddsOneWhenFiredByLeader() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var dengar = scn.GetDSCard("dengar");

        FireAtDengar(scn, leia, 2);
        assertTrue(dengar.isHit());
    }

    @Test
    public void NabooSecurityOfficerBlasterAddsOnlyOneWhenFiredByLeader() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var dengar = scn.GetDSCard("dengar");

        FireAtDengar(scn, leia, 1);
        assertFalse(dengar.isHit());
    }

    @Test
    public void NabooSecurityOfficerBlasterMayTargetCreature() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var mynock = scn.GetDSCard("mynock");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, mynock);
        scn.AttachCardsTo(luke, blaster);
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
