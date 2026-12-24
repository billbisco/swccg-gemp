package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_1_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_156");
                    put("leia", "1_17");
                    put("rebel", "1_28");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("tempest", "8_171");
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
    public void LeiasSportingBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blaster").getBlueprint();

        assertEquals("Leia's Sporting Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private int ForceUsedToDeployOn(String name) {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLSHand(blaster);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("rebel"), scn.GetLSCard("jawa"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(blaster);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("jawa")));
        scn.LSChooseCard(scn.GetLSCard(name));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(name), blaster));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LeiasSportingBlasterDeploysOnLeiaForOneForceOrOnYourWarriorForTwo() {
        assertEquals(1, ForceUsedToDeployOn("leia"));
        assertEquals(2, ForceUsedToDeployOn("rebel"));
    }

    private VirtualTableScenario Fires(String shooter, String target, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard(target));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LeiasSportingBlasterHitsIfDestinyMinusOneIsMoreThanDefenseValueAndLeiaMakesForfeitZero() {
        //test1: 3 - 1 > 1, fired by Leia; test2: 2 - 1 is not
        //test3: fired by another warrior, forfeit stays
        var scn = Fires("leia", "trooper", 3);
        assertTrue(scn.GetDSCard("trooper").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("trooper")));
        scn = Fires("leia", "trooper", 2);
        assertFalse(scn.GetDSCard("trooper").isHit()); //test2
        scn = Fires("rebel", "trooper", 3);
        assertTrue(scn.GetDSCard("trooper").isHit()); //test3
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    @Test
    public void LeiasSportingBlasterMayTargetVehicle() {
        //test1: 6 - 1 > armor 4
        var scn = Fires("rebel", "tempest", 6);
        assertTrue(scn.GetDSCard("tempest").isHit()); //test1
    }
}
