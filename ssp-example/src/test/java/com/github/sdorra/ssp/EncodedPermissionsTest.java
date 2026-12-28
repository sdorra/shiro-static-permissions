/*
 * The MIT License
 *
 * Copyright 2016 Sebastian Sdorra.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */


package com.github.sdorra.ssp;

import com.github.sdorra.shiro.ShiroRule;
import com.github.sdorra.shiro.SubjectAware;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@SubjectAware(
  username = "trillian",
  password = "secret",
  configuration = "classpath:com/github/sdorra/ssp/shiro.ini"
)
public class EncodedPermissionsTest {

  @Rule
  public ShiroRule rule = new ShiroRule();

  @Test
  public void encodesInstanceIdsAcrossGeneratedOverloads() {
    EncodedRepository repository = new EncodedRepository();
    assertEquals("repositories:create", EncodedRepositoryPermissions.create().asShiroString());
    assertEquals("repositories:fork", EncodedRepositoryPermissions.custom("fork").asShiroString());
    assertEquals("repositories:delete:1234", EncodedRepositoryPermissions.delete(repository).asShiroString());
    assertTrue(EncodedRepositoryPermissions.delete("original").isPermitted());
    EncodedRepositoryPermissions.delete().check(repository);
    assertEquals("repositories:merge:1234", EncodedRepositoryPermissions.custom("merge", repository).asShiroString());
    assertTrue(EncodedRepositoryPermissions.customActionCheck("merge").isPermitted(repository));
  }

  public static class FixtureEncoder implements PermissionIdEncoder {
    @Override
    public String encode(String id) {
      if (!"original".equals(id)) {
        throw new IllegalArgumentException("Expected the original ID");
      }
      return "1234";
    }
  }
}

@StaticPermissions(value = "repositories", idEncoder = EncodedPermissionsTest.FixtureEncoder.class,
  custom = true, customGlobal = true)
class EncodedRepository implements PermissionObject {
  @Override
  public String getId() {
    return "original";
  }
}
